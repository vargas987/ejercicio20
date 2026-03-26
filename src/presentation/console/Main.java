package presentation.console;

import application.service.ConversorService;

import java.util.logging.Logger;
import java.util.logging.Level;

public class Main {

    private static final Logger logger = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        ConversorService service = new ConversorService();

        
        log(service, 5,       "km",         "millas");

      
        log(service, 500,     "cm",         "millas");

        
        log(service, 1000,    "pulgadas",   "km");

    
        log(service, 10,      "kg",         "libras");

        log(service, 500_000, "mg",         "libras");

       
        log(service, 25,      "celsius",    "fahrenheit");
        log(service, 300,     "kelvin",     "celsius");
        log(service, 98.6,    "fahrenheit", "kelvin");

        log(service, 10,      "litros",     "galones");
        log(service, 1,       "gal",        "ml");
    }

    private static void log(ConversorService service, double valor, String origen, String destino) {
        double resultado = service.convertir(valor, origen, destino);
        logger.log(Level.INFO, "{0} {1} = {2} {3}",
            new Object[]{valor, origen, String.format("%.6f", resultado), destino});
    }
}
