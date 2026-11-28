package com.cafeteria.modelos;

/*Interfaz funcional que define el contrato para aplicar una regla de descuento.*/
@FunctionalInterface
public interface ReglaDescuento {

    double calcularDescuento(double montoTotal);
}
