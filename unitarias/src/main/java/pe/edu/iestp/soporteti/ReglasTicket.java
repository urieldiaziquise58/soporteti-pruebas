package pe.edu.iestp.soporteti;

/**
 * Reglas de negocio de la mesa de ayuda SoporteTI.
 * Sesión 2 (camino básico): evaluarAtencion tiene V(G) = 7  -> ver docs/02-camino-basico.md
 */
public class ReglasTicket {

    // Tiempo máximo de atención (SLA) en horas según la prioridad
    public static int limiteSla(String prioridad) {
        switch (prioridad) {
            case "Alta":  return 4;
            case "Media": return 24;
            default:      return 72;
        }
    }

    /**
     * Decide cómo atender un ticket.
     * Devuelve CRITICO, ESCALADO, ALTO, MEDIO o BAJO.
     */
    public static String evaluarAtencion(String prioridad, boolean urgente, int horasEspera) {
        if (prioridad == null || horasEspera < 0) {                 // 1 y 2
            throw new IllegalArgumentException("Datos del ticket inválidos");
        }
        String nivel;
        if (prioridad.equals("Alta")) {                              // 3
            nivel = "ALTO";
        } else if (prioridad.equals("Media")) {                      // 4
            nivel = "MEDIO";
        } else {
            nivel = "BAJO";
        }
        if (urgente) {                                               // 5
            return "CRITICO";
        } else if (horasEspera > limiteSla(prioridad)) {             // 6
            return "ESCALADO";
        }
        return nivel;
    }

    // Un ticket se puede cerrar si no está cerrado y lo cierra un Administrador o un Técnico
    public static boolean puedeCerrar(String estado, String rol) {
        if ("Cerrado".equals(estado)) {
            return false;
        }
        return "Administrador".equals(rol) || "Técnico".equals(rol);
    }

    // El título es válido si tiene 5 o más caracteres (sin contar espacios de los bordes)
    public static boolean tituloValido(String titulo) {
        return titulo != null && titulo.trim().length() >= 5;
    }
}
