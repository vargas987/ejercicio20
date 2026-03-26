package domain.model;

/**
 * Fachada de conversión de unidades.
 * <p>
 * Delega en {@link GrafoConversiones} para conversiones multiplicativas
 * (longitud, peso, volumen). La temperatura se maneja aquí de forma separada
 * porque sus conversiones son afines (multiplicación + desplazamiento),
 * no puramente multiplicativas, y no pueden representarse como aristas simples
 * en el grafo.
 */
public final class Conversor {

    private static final String CELSIUS = "celsius";
    private static final String FAHRENHEIT = "fahrenheit";
    private static final String KELVIN = "kelvin";

    private static final double C_A_F_MULT = 9.0 / 5.0;
    private static final double C_A_F_ADD = 32.0;
    private static final double KELVIN_OFFSET = 273.15;

    private Conversor() {
        // Clase de utilidad estática; no debe ser instanciada.
        throw new UnsupportedOperationException("Clase de utilidad, no instanciable");
    }

    /**
     * Convierte {@code valor} de la unidad {@code origen} a {@code destino}.
     * Detecta automáticamente si la conversión es de temperatura y la maneja
     * de forma especial;lo demás se delega al grafo de conversiones.
     */
    public static double convertir(double valor, String origen, String destino) {
        String o = origen.toLowerCase().trim();
        String d = destino.toLowerCase().trim();

        if (esTemperatura(o) || esTemperatura(d)) {
            return convertirTemperatura(valor, o, d);
        }
        return GrafoConversiones.obtenerInstancia().convertir(valor, o, d);
    }

    // ---------- Temperatura ----------

    private static boolean esTemperatura(String unidad) {
        return unidad.equals(CELSIUS) || unidad.equals(FAHRENHEIT) || unidad.equals(KELVIN);
    }

    /**
     * Convierte temperatura usando Celsius como unidad base intermedia,
     * lo que permite encadenar cualquier par de unidades soportadas.
     */
    private static double convertirTemperatura(double valor, String origen, String destino) {
        return desdeCelsius(aCelsius(valor, origen), destino);
    }

    private static double aCelsius(double valor, String origen) {
        switch (origen) {
            case CELSIUS:
                return valor;
            case FAHRENHEIT:
                return (valor - C_A_F_ADD) / C_A_F_MULT;
            case KELVIN:
                return valor - KELVIN_OFFSET;
            default:
                throw new IllegalArgumentException("Unidad de temperatura inválida: " + origen);
        }
    }

    private static double desdeCelsius(double celsius, String destino) {
        switch (destino) {
            case CELSIUS:
                return celsius;
            case FAHRENHEIT:
                return celsius * C_A_F_MULT + C_A_F_ADD;
            case KELVIN:
                return celsius + KELVIN_OFFSET;
            default:
                throw new IllegalArgumentException("Unidad de temperatura inválida: " + destino);
        }
    }
}
