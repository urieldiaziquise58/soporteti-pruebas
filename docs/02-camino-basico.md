# Sesión 2 – Método del camino básico y cobertura de código

Método bajo análisis: `ReglasTicket.evaluarAtencion(prioridad, urgente, horasEspera)` (`unitarias/src/main/java/pe/edu/iestp/soporteti/ReglasTicket.java`).

## 1. Código numerado

```java
if (prioridad == null || horasEspera < 0) {   // A: prioridad == null   B: horasEspera < 0
    throw new IllegalArgumentException(...);  // C
}
if (prioridad.equals("Alta")) {               // D
    nivel = "ALTO";                           // E
} else if (prioridad.equals("Media")) {       // F
    nivel = "MEDIO";                          // G
} else {
    nivel = "BAJO";                           // H
}
if (urgente) {                                // I
    return "CRITICO";                         // J
} else if (horasEspera > limiteSla(prioridad)) { // K
    return "ESCALADO";                        // L
}
return nivel;                                 // M
```

## 2. Grafo de flujo

```mermaid
flowchart TD
    A{A: prioridad nula?} -- sí --> C[C: lanza excepción]
    A -- no --> B{B: horas < 0?}
    B -- sí --> C
    B -- no --> D{D: es Alta?}
    D -- sí --> E[E: nivel = ALTO]
    D -- no --> F{F: es Media?}
    F -- sí --> G[G: nivel = MEDIO]
    F -- no --> H[H: nivel = BAJO]
    E --> I
    G --> I
    H --> I
    I{I: urgente?} -- sí --> J[J: CRITICO]
    I -- no --> K{K: horas > SLA?}
    K -- sí --> L[L: ESCALADO]
    K -- no --> M[M: return nivel]
    C --> X((fin))
    J --> X
    L --> X
    M --> X
```

## 3. Complejidad ciclomática V(G)

- Nodos de decisión (predicados): A, B, D, F, I, K = **6**  →  V(G) = 6 + 1 = **7**
- Por aristas y nodos: E = 19, N = 14  →  V(G) = E − N + 2 = 19 − 14 + 2 = **7**
- Por regiones del grafo: **7**

Son necesarios **7 casos de prueba** para recorrer todos los caminos independientes.

## 4. Caminos independientes y casos de prueba

| Camino | Recorrido | Entrada | Salida esperada | Prueba JUnit |
|---|---|---|---|---|
| 1 | A → C → fin | `null`, false, 1 | `IllegalArgumentException` | `camino1_prioridadNula` |
| 2 | A → B → C → fin | "Media", false, −1 | `IllegalArgumentException` | `camino2_horasNegativas` |
| 3 | A → B → D → E → I → K → M | "Alta", false, 2 | `ALTO` | `camino3_alta` |
| 4 | A → B → D → F → G → I → K → M | "Media", false, 10 | `MEDIO` | `camino4_media` |
| 5 | A → B → D → F → H → I → K → M | "Baja", false, 10 | `BAJO` | `camino5_baja` |
| 6 | A → B → D → F → H → I → J | "Baja", true, 0 | `CRITICO` | `camino6_urgente` |
| 7 | A → B → D → F → G → I → K → L | "Media", false, 30 | `ESCALADO` | `camino7_escalado` |

## 5. Cobertura de código

Los 7 caminos cubren el 100 % de las sentencias y de las ramas de `evaluarAtencion`.

Para medirla:

- **IntelliJ:** clic derecho sobre `ReglasTicketTest` → *Run 'ReglasTicketTest' with Coverage*.
- **Maven (JaCoCo):** `mvn test` dentro de `unitarias/` y abrir `unitarias/target/site/jacoco/index.html`.

Captura el reporte y pégalo aquí: `docs/img/cobertura.png`.
