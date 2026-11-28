package com.cafeteria.modelos;

/**
 * Representa una bebida de la cafeteria.
 */
public class Bebida extends Producto {

    private final String tamanio;

    public Bebida(String nombre, double precioBase, String tamanio) {
        super(nombre, precioBase);
        this.tamanio = (tamanio == null || tamanio.trim().isEmpty()) ? "Mediana" : tamanio.trim();
    }

    public String getTamanio() {
        return tamanio;
    }

    @Override
    public double calcularPrecioFinal() {
        if ("Grande".equalsIgnoreCase(tamanio)) {
            return getPrecioBase() + 1.50;
        }
        if ("Pequena".equalsIgnoreCase(tamanio) || "Pequeña".equalsIgnoreCase(tamanio)) {
            return Math.max(0.0, getPrecioBase() - 0.50);
        }
        return getPrecioBase();
    }

    @Override
    public String getCategoria() {
        return "Bebida - " + tamanio;
    }
}
