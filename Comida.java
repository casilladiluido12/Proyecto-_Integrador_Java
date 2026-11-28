package com.cafeteria.modelos;

/**
 * Representa un producto de comida de la cafeteria.
 * Hereda de ~Producto~ y aplica polimorfismo al incluir un recargo
 * minimo cuando requiere preparacion caliente.
 */
public class Comida extends Producto {

    private final boolean esCaliente;

    public Comida(String nombre, double precioBase, boolean esCaliente) {
        super(nombre, precioBase);
        this.esCaliente = esCaliente;
    }

    public boolean isEsCaliente() {
        return esCaliente;
    }

    @Override
    public double calcularPrecioFinal() {
        return esCaliente ? getPrecioBase() + 0.75 : getPrecioBase();
    }

    @Override
    public String getCategoria() {
        return esCaliente ? "Comida caliente" : "Comida fria";
    }
}
