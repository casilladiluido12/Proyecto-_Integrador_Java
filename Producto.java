package com.cafeteria.modelos;

import java.util.Locale;

/*Clase base abstracta que representa un producto ofrecido en la cafeteria.*/
public abstract class Producto {

    private final String nombre;
    private final double precioBase;

    public Producto(String nombre, double precioBase) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacio.");
        }
        if (precioBase < 0) {
            throw new IllegalArgumentException("El precio base no puede ser negativo.");
        }
        this.nombre = nombre.trim();
        this.precioBase = precioBase;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public abstract double calcularPrecioFinal();

    public abstract String getCategoria();

    @Override
    public String toString() {
        return String.format(Locale.US, "%s (%s) - $%.2f", nombre, getCategoria(), calcularPrecioFinal());
    }
}
