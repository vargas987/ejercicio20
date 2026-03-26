package application.service;

import domain.model.Conversor;

public class ConversorService {

   
    public double convertir(double valor, String origen, String destino) {
        return Conversor.convertir(valor, origen, destino);
    }
}
