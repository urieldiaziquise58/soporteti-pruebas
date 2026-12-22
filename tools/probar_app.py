#!/usr/bin/env python3
"""Prueba de humo HTTP de SoporteTI 3.0 (sin navegador): roles, permisos, tickets, dashboard, usuarios y auditoría.
Uso:  python probar_app.py [URL_BASE]      (por defecto http://localhost/soporteti/)
Requiere:  pip install requests   y la base recién instalada con soporteti.sql.
ATENCIÓN: modifica datos (crea usuarios/comentarios); reinstale la base después."""
import re, sys, requests
BASE = (sys.argv[1] if len(sys.argv) > 1 else "http://localhost/soporteti/").rstrip("/") + "/"
ok = fallos = 0
def check(nombre, cond, detalle=""):
    global ok, fallos
    if cond: ok += 1; print("  OK   ", nombre)
    else: fallos += 1; print("  FALLA", nombre, detalle)
def token(html):
    m = re.search(r'name="csrf_token" value="([^"]+)"', html); return m.group(1) if m else ""
def sesion(u, c):
    s = requests.Session(); h = s.get(BASE + "login.php").text
    r = s.post(BASE + "login.php", data={"usuario": u, "clave": c, "csrf_token": token(h)}); return s, r
def post(s, pagina, datos, url_form=None):
    h = s.get(BASE + (url_form or pagina)).text
    datos = dict(datos, csrf_token=token(h)); return s.post(BASE + pagina, data=datos)
def kpi(html, id_): return int(re.search(r'id="%s">(\d+)<' % id_, html).group(1))

print("Login y roles")
ana, r = sesion("ana", "1234"); check("ana entra al panel", "Rol: Administrador" in r.text)
luis, r = sesion("luis", "abcd"); check("luis entra como Técnico", "Rol: Técnico" in r.text)
check("menú de ana: dashboard, usuarios, auditoría", all(x in ana.get(BASE+"panel.php").text for x in ("enlaceDashboard","enlaceUsuarios","enlaceAuditoria")))
t = luis.get(BASE + "panel.php").text
check("menú de luis: dashboard sí, usuarios/auditoría no", "enlaceDashboard" in t and "enlaceUsuarios" not in t and "enlaceAuditoria" not in t)
_, r = sesion("pedro", "0000"); check("pedro bloqueado", "Usuario bloqueado" in r.text)
_, r = sesion("ana", "9999"); check("clave incorrecta", "Usuario o clave incorrectos" in r.text)
check("luis no entra a usuarios.php (403)", luis.get(BASE+"usuarios.php").status_code == 403)
check("luis no entra a auditoria.php (403)", luis.get(BASE+"auditoria.php").status_code == 403)
check("sin sesión redirige al login", requests.get(BASE+"dashboard.php", allow_redirects=False).status_code == 302)

print("Solicitante (rol mínimo)")
admin = ana
post(admin, "usuarios.php", {"accion":"crear","nombre":"Sofia Soli","usuario":"soli","clave":"soli1","rol":"SOLICITANTE"})
soli, r = sesion("soli", "soli1"); check("solicitante entra", "Rol: Solicitante" in r.text)
p = soli.get(BASE+"panel.php").text
check("solicitante sin tickets propios no ve ninguno", "0 tickets en el sistema" in p and "btnCerrar-" not in p)
check("solicitante no ve dashboard (403)", soli.get(BASE+"dashboard.php").status_code == 403)
check("solicitante no ve TK-001 (403)", soli.get(BASE+"ticket.php?codigo=TK-001").status_code == 403)
r = post(soli, "nuevo.php", {"titulo":"Mouse roto del laboratorio","descripcion":"No responde","categoria":"Hardware","prioridad":"media"})
check("solicitante crea ticket", "Ticket registrado" in r.text)
p = soli.get(BASE+"panel.php").text; check("ve solo su ticket", "1 tickets en el sistema" in p or "1 ticket" in p, p[p.find('id="resultado"'):][:80])
codigo = re.search(r'ver-(TK-\d+)', p).group(1)
r = soli.post(BASE+"panel.php", data={"cerrar": "TK-001", "csrf_token": token(p)}); check("solicitante no puede cerrar (403)", r.status_code == 403)
check("solicitante ve su ticket", soli.get(BASE+"ticket.php?codigo="+codigo).status_code == 200)

print("Detalle del ticket: asignar, transiciones, comentarios, historial")
u = "ticket.php?codigo=" + codigo
r = post(luis, u, {"accion":"estado","nuevoEstado":"En proceso"}, u).text if False else None
h = luis.get(BASE+u); r = luis.post(BASE+u, data={"accion":"estado","nuevoEstado":"En proceso","csrf_token":token(h.text)}, allow_redirects=True)
check("sin técnico no pasa a En proceso", "Asigne un técnico" in r.text)
ids = dict(re.findall(r'<option value="(\d+)"[^>]*>([^<]+)</option>', r.text))
luis_id = [k for k,v in ids.items() if v == "Luis Mamani"][0]
r = luis.post(BASE+u, data={"accion":"asignar","asignado":luis_id,"csrf_token":token(r.text)}, allow_redirects=True); check("asignar a Luis", "Ticket asignado a luis" in r.text and "Luis Mamani" in r.text)
r = luis.post(BASE+u, data={"accion":"estado","nuevoEstado":"En proceso","csrf_token":token(r.text)}, allow_redirects=True); check("pasa a En proceso", "Estado cambiado a En proceso" in r.text)
r = luis.post(BASE+u, data={"accion":"estado","nuevoEstado":"En proceso","csrf_token":token(r.text)}, allow_redirects=True); check("no repite estado", "ya está en ese estado" in r.text)
r = luis.post(BASE+u, data={"accion":"estado","nuevoEstado":"Cerrado","csrf_token":token(r.text)}, allow_redirects=True); check("cierra", "Estado cambiado a Cerrado" in r.text)
r = luis.post(BASE+u, data={"accion":"estado","nuevoEstado":"En proceso","csrf_token":token(r.text)}, allow_redirects=True); check("cerrado no pasa directo a En proceso", "solo se puede reabrir" in r.text)
r = luis.post(BASE+u, data={"accion":"comentar","comentario":"Nota interna técnica","interno":"on","csrf_token":token(r.text)}, allow_redirects=True); check("comentario interno visible al técnico", "Nota interna técnica" in r.text and "[INTERNO]" in r.text)
r = luis.post(BASE+u, data={"accion":"comentar","comentario":"","csrf_token":token(r.text)}, allow_redirects=True); check("comentario vacío rechazado", "Escriba un comentario" in r.text)
r = soli.post(BASE+u, data={"accion":"comentar","comentario":"Gracias por la ayuda","interno":"on","csrf_token":token(soli.get(BASE+u).text)}, allow_redirects=True)
check("solicitante comenta (nunca interno)", "Gracias por la ayuda" in r.text and "[INTERNO]" not in r.text.split("Gracias por la ayuda")[0].split("<li")[-1])
check("solicitante NO ve el comentario interno", "Nota interna técnica" not in soli.get(BASE+u).text)
check("solicitante no ve formulario de estado/asignar", "formEstado" not in soli.get(BASE+u).text and "formAsignar" not in soli.get(BASE+u).text)
r = soli.post(BASE+u, data={"accion":"estado","nuevoEstado":"Abierto","csrf_token":token(soli.get(BASE+u).text)}); check("solicitante no cambia estado (403)", r.status_code == 403)
h = luis.get(BASE+u).text; check("historial registra asignado_a y estado", h.count("<td>estado</td>") >= 3 and "asignado_a" in h)
r = luis.post(BASE+u, data={"accion":"estado","nuevoEstado":"Abierto"}); check("POST sin CSRF rechazado (403)", r.status_code == 403)

print("Dashboard")
d = ana.get(BASE+"dashboard.php").text
j = ana.get(BASE+"api/dashboard.php").json()
check("KPI total = API", kpi(d,"kpiTotal") == j["total"] == 9, (kpi(d,"kpiTotal"), j["total"]))
check("abiertos+proceso+cerrados = total", j["abiertos"]+j["en_proceso"]+j["cerrados"] == j["total"])
check("vencidos incluye TK-001 y TK-002", j["vencidos"] >= 2 and {"TK-001","TK-002"} <= {x["codigo"] for x in j["lista_vencidos"]})
check("API dashboard sin sesión 401", requests.get(BASE+"api/dashboard.php").status_code == 401)
check("API dashboard solicitante 403", soli.get(BASE+"api/dashboard.php").status_code == 403)
jf = ana.get(BASE+"api/dashboard.php?desde=2000-01-01&hasta=2000-01-02").json(); check("filtro de fechas sin resultados", jf["total"] == 0)
check("fechas invertidas muestran error", "no puede ser mayor" in ana.get(BASE+"dashboard.php?desde=2026-12-31&hasta=2026-01-01").text)

print("Usuarios y auditoría")
r = post(admin, "usuarios.php", {"accion":"rol","usuario_id":"3","rol":"SOLICITANTE"}); check("cambia rol de rosa", "Rol de rosa cambiado a Solicitante" in r.text)
rosa, r = sesion("rosa", "r2026"); check("rosa ya es Solicitante", "Rol: Solicitante" in r.text and rosa.get(BASE+"dashboard.php").status_code == 403)
post(admin, "usuarios.php", {"accion":"rol","usuario_id":"3","rol":"TECNICO"})
r = post(admin, "usuarios.php", {"accion":"bloqueo","usuario_id":"2","bloquear":"1"}); check("bloquea a luis", "luis bloqueado" in r.text)
_, r = sesion("luis", "abcd"); check("luis bloqueado no entra", "Usuario bloqueado" in r.text)
post(admin, "usuarios.php", {"accion":"bloqueo","usuario_id":"2","bloquear":"0"})
r = post(admin, "usuarios.php", {"accion":"bloqueo","usuario_id":"1","bloquear":"1"}); check("no puede bloquearse a sí misma", "propia cuenta" in r.text)
r = post(admin, "usuarios.php", {"accion":"crear","nombre":"X","usuario":"ana","clave":"1234","rol":"TECNICO"}); check("crear usuario repetido", "El usuario ya existe" in r.text)
r = post(admin, "usuarios.php", {"accion":"crear","nombre":"X","usuario":"ab","clave":"1234","rol":"TECNICO"}); check("crear usuario inválido", "Revise los datos" in r.text)
a = ana.get(BASE+"auditoria.php").text
for acc in ("login_ok","login_fallido","login_bloqueado","ticket_creado","ticket_asignado","ticket_estado","comentario_agregado","usuario_rol_cambiado","usuario_bloqueado","usuario_creado","acceso_denegado"):
    check("auditoría registró " + acc, '<td class="accion">%s</td>' % acc in a or acc in a)
a2 = ana.get(BASE+"auditoria.php?accion=login_fallido").text; check("filtro por acción", 'class="accion">login_ok' not in a2 and 'class="accion">login_fallido' in a2)
check("no se guarda ninguna clave en auditoría", "1234" not in a and "soli1" not in a)

print("Registro público")
reg = requests.Session(); h = reg.get(BASE+"registro.php").text
r = reg.post(BASE+"registro.php", data={"nombre":"Nueva Cuenta","usuario":"nueva_cta","clave":"abcd1234","csrf_token":token(h)}); check("registro crea cuenta", "Cuenta creada" in r.text)
_, r = sesion("nueva_cta", "abcd1234"); check("cuenta nueva es Solicitante", "Rol: Solicitante" in r.text)

print(f"\n{ok} correctas, {fallos} con fallas"); sys.exit(1 if fallos else 0)
