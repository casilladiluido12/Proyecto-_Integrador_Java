package com.cafeteria.modelos;

/*Objeto inmutable que encapsula el resultado del calculo de un descuento.
Permite transportar datos desde la capa de logica hacia la vista sin acoplarlas.*/
public class ResultadoDescuento {

    private final double montoOriginal;
    private final double descuentoAplicado;
    private final double montoFinal;
    private final String nombreRegla;

    public ResultadoDescuento(double montoOriginal, double descuentoAplicado, String nombreRegla) {
        this.montoOriginal = montoOriginal;
        this.descuentoAplicado = descuentoAplicado;
        this.montoFinal = montoOriginal - descuentoAplicado;
        this.nombreRegla = nombreRegla;
    }

    public double getMontoOriginal() {
        return montoOriginal;
    }

    public double getDescuentoAplicado() {
        return descuentoAplicado;
    }

    public double getMontoFinal() {
        return montoFinal;
    }

    public String getNombreRegla() {
        return nombreRegla;
    }

    public boolean tieneDescuento() {
        return descuentoAplicado > 0.0;
    }
}
