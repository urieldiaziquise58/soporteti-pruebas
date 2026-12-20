package pe.edu.iestp.soporteti;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

// Sesión 3: pruebas unitarias con JUnit 5 y el patrón Arrange - Act - Assert
class ReglasTicketTest {

    // ---------- Los 7 caminos independientes de evaluarAtencion (sesión 2) ----------

    @Test
    @DisplayName("Camino 1: prioridad nula lanza excepción")
    void camino1_prioridadNula() {
        // Arrange
        String prioridad = null;
        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> ReglasTicket.evaluarAtencion(prioridad, false, 1));
    }

    @Test
    @DisplayName("Camino 2: horas negativas lanza excepción")
    void camino2_horasNegativas() {
        assertThrows(IllegalArgumentException.class,
                () -> ReglasTicket.evaluarAtencion("Media", false, -1));
    }

    @Test
    @DisplayName("Camino 3: prioridad Alta dentro del SLA -> ALTO")
    void camino3_alta() {
        String resultado = ReglasTicket.evaluarAtencion("Alta", false, 2);   // Arrange + Act
        assertEquals("ALTO", resultado);                                      // Assert
    }

    @Test
    @DisplayName("Camino 4: prioridad Media dentro del SLA -> MEDIO")
    void camino4_media() {
        assertEquals("MEDIO", ReglasTicket.evaluarAtencion("Media", false, 10));
    }

    @Test
    @DisplayName("Camino 5: prioridad Baja dentro del SLA -> BAJO")
    void camino5_baja() {
        assertEquals("BAJO", ReglasTicket.evaluarAtencion("Baja", false, 10));
    }

    @Test
    @DisplayName("Camino 6: ticket urgente -> CRITICO")
    void camino6_urgente() {
        assertEquals("CRITICO", ReglasTicket.evaluarAtencion("Baja", true, 0));
    }

    @Test
    @DisplayName("Camino 7: fuera del SLA -> ESCALADO")
    void camino7_escalado() {
        assertEquals("ESCALADO", ReglasTicket.evaluarAtencion("Media", false, 30));
    }

    // ---------- Más pruebas ----------

    @ParameterizedTest(name = "SLA de {0} = {1} horas")
    @CsvSource({"Alta,4", "Media,24", "Baja,72", "Otra,72"})
    void limiteSlaPorPrioridad(String prioridad, int horas) {
        assertEquals(horas, ReglasTicket.limiteSla(prioridad));
    }

    @Test
    void limiteDelSlaSeCuentaExacto() {
        // exactamente 4 h en prioridad Alta todavía está dentro del SLA
        assertEquals("ALTO", ReglasTicket.evaluarAtencion("Alta", false, 4));
        assertEquals("ESCALADO", ReglasTicket.evaluarAtencion("Alta", false, 5));
    }

    @ParameterizedTest(name = "cerrar estado={0}, rol={1} -> {2}")
    @CsvSource({
            "Abierto,Administrador,true",
            "En proceso,Técnico,true",
            "Cerrado,Administrador,false",
            "Abierto,Visitante,false"
    })
    void puedeCerrar(String estado, String rol, boolean esperado) {
        assertEquals(esperado, ReglasTicket.puedeCerrar(estado, rol));
    }

    @Test
    void validacionDeTitulo() {
        assertAll("título",
                () -> assertTrue(ReglasTicket.tituloValido("Impresora")),
                () -> assertTrue(ReglasTicket.tituloValido("  Redes  ")),
                () -> assertFalse(ReglasTicket.tituloValido("PC")),
                () -> assertFalse(ReglasTicket.tituloValido("     ")),
                () -> assertFalse(ReglasTicket.tituloValido(null)));
    }
}
