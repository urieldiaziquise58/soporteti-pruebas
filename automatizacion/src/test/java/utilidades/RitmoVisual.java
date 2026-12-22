package utilidades;

/**
 * Pausas opcionales para que una demostracion visual de Selenium sea legible.
 * No reemplaza WebDriverWait ni se usa para sincronizar condiciones.
 * Configuracion: -DritmoVisual=900 (milisegundos); 0 desactiva las pausas.
 * En modo headless se desactiva automaticamente.
 */
public final class RitmoVisual {
    private RitmoVisual() {}

    private static long duracion(String propiedad, long predeterminado) {
        if (Boolean.parseBoolean(System.getProperty("headless", "false"))) return 0;
        try {
            return Math.max(0, Long.parseLong(System.getProperty(propiedad, Long.toString(predeterminado))));
        } catch (NumberFormatException e) {
            return predeterminado;
        }
    }

    public static void despuesDeEscribir() { pausar(duracion("ritmoVisual.escritura", 350)); }
    public static void despuesDeClic() { pausar(duracion("ritmoVisual.clic", 900)); }
    public static void despuesDeNavegar() { pausar(duracion("ritmoVisual.navegacion", 1200)); }

    private static void pausar(long milisegundos) {
        if (milisegundos == 0) return;
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("La demostracion fue interrumpida", e);
        }
    }
}
