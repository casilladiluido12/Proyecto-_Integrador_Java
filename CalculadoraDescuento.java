package com.cafeteria.modelos;

import java.util.Objects;

/**
 * Servicio de dominio encargado de calcular descuentos sobre los pedidos de la cafeteria.
 * Principio Abierto/Cerrado (OCP) de SOLID
 * Ademas mantiene alta cohesion y bajo acoplamiento
 */
public class CalculadoraDescuento {

    public static final ReglaDescuento REGLA_ESTANDAR =
            montoTotal -> (montoTotal > 10.0) ? montoTotal * 0.15 : 0.0;

    
    public static final ReglaDescuento REGLA_CLIENTE_FRECUENTE =
            montoTotal -> (montoTotal > 25.0) ? montoTotal * 0.25 : montoTotal * 0.10;

    private final ReglaDescuento reglaActiva;
    private final String nombreRegla;

    public CalculadoraDescuento() {
        this(REGLA_ESTANDAR, "Descuento estandar (> $10: 15%, <= $10: 0%)");
    }

    public CalculadoraDescuento(ReglaDescuento reglaActiva, String nombreRegla) {
        this.reglaActiva = Objects.requireNonNull(reglaActiva, "La regla de descuento no puede ser nula.");
        this.nombreRegla = (nombreRegla == null || nombreRegla.trim().isEmpty())
                ? "Regla personalizada"
                : nombreRegla.trim();
    }

    /**
     * Evalua la regla activa sobre el monto indicado.*/
    public ResultadoDescuento calcular(double montoTotal) {
        return calcularConRegla(montoTotal, this.reglaActiva, this.nombreRegla);
    }

    /*Permite aplicar cualquier regla de descuento */
    public ResultadoDescuento calcularConRegla(double montoTotal, ReglaDescuento regla, String descripcion) {
        if (montoTotal < 0) {
            throw new IllegalArgumentException("El monto total no puede ser negativo.");
        }
        Objects.requireNonNull(regla, "La regla de descuento no puede ser nula.");

        double descuento = regla.calcularDescuento(montoTotal);
        if (descuento < 0) {
            descuento = 0.0;
        } else if (descuento > montoTotal) {
            descuento = montoTotal;
        }
        return new ResultadoDescuento(montoTotal, descuento, descripcion);
    }
}
