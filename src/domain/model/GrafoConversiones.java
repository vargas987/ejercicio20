package domain.model;

import java.util.*;


public enum GrafoConversiones {

    INSTANCIA;

   
    private static final Map<String, String> ALIAS = new HashMap<>();

    static {
        ALIAS.put("litros", "l");
        ALIAS.put("galones", "gal");
        ALIAS.put("mililitros", "ml");
        ALIAS.put("metros", "m");
        ALIAS.put("kilómetros", "km");
        ALIAS.put("kilometros", "km");
        ALIAS.put("gramos", "g");
        ALIAS.put("kilogramos", "kg");
        ALIAS.put("miligramos", "mg");
    }

    private final Map<String, Map<String, Double>> grafo = new HashMap<>();

    GrafoConversiones() {
        inicializarGrafo();
    }

    public static GrafoConversiones obtenerInstancia() {
        return INSTANCIA;
    }

    
     
    private void agregarConversion(String origen, String destino, double factor) {
        grafo.computeIfAbsent(origen, k -> new HashMap<>()).put(destino, factor);
        grafo.computeIfAbsent(destino, k -> new HashMap<>()).put(origen, 1.0 / factor);
    }

    private void inicializarGrafo() {
     
        agregarConversion("km", "m", 1000.0);
        agregarConversion("m", "cm", 100.0);
        agregarConversion("cm", "mm", 10.0);
        agregarConversion("km", "millas", 0.621371);
        agregarConversion("m", "pies", 3.28084);
        agregarConversion("pies", "pulgadas", 12.0);
        agregarConversion("m", "yardas", 1.09361);

        agregarConversion("kg", "g", 1000.0);
        agregarConversion("g", "mg", 1000.0);
        agregarConversion("kg", "libras", 2.20462);
        agregarConversion("libras", "onzas", 16.0);

        agregarConversion("l", "ml", 1000.0);
        agregarConversion("l", "gal", 0.264172);
        agregarConversion("l", "fl_oz", 33.814);
    }



    
    private List<String> buscarCamino(String origen, String destino) {
        if (origen.equals(destino)) {
            return Collections.singletonList(origen);
        }

        Map<String, Double> vecinosOrigen = grafo.get(origen);
        if (vecinosOrigen == null) return Collections.emptyList();

        
        if (vecinosOrigen.containsKey(destino)) {
            List<String> directo = new ArrayList<>();
            directo.add(origen);
            directo.add(destino);
            return directo;
        }

        Queue<List<String>> cola = new LinkedList<>();
        Set<String> visitados = new HashSet<>();

        List<String> inicio = new ArrayList<>();
        inicio.add(origen);
        cola.add(inicio);
        visitados.add(origen);

        while (!cola.isEmpty()) {
            List<String> camino = cola.poll();
            String nodoActual = camino.getLast();

            for (String vecino : grafo.getOrDefault(nodoActual, Collections.emptyMap()).keySet()) {
                if (vecino.equals(destino)) {
                    List<String> resultado = new ArrayList<>(camino);
                    resultado.add(vecino);
                    return resultado;
                }
                if (!visitados.contains(vecino)) {
                    visitados.add(vecino);
                    List<String> nuevoCamino = new ArrayList<>(camino);
                    nuevoCamino.add(vecino);
                    cola.add(nuevoCamino);
                }
            }
        }
        return Collections.emptyList();
    }

    /**
     * Multiplica los factores de cada arista del camino.
     */
    private double calcularFactor(List<String> camino) {
        double factor = 1.0;
        for (int i = 0; i < camino.size() - 1; i++) {
            factor *= grafo.get(camino.get(i)).get(camino.get(i + 1));
        }
        return factor;
    }

    

    
    public double convertir(double cantidad, String origen, String destino) {
        String origenNorm = normalizar(origen);
        String destinoNorm = normalizar(destino);

        List<String> camino = buscarCamino(origenNorm, destinoNorm);
        if (camino.isEmpty()) {
            throw new IllegalArgumentException(
                    "No existe ruta de conversión entre '" + origen + "' y '" + destino + "'"
            );
        }
        return cantidad * calcularFactor(camino);
    }

    private String normalizar(String unidad) {
        String u = unidad.toLowerCase().trim();
        return ALIAS.getOrDefault(u, u);
    }
}
