package com.cafeteria;

import com.cafeteria.modelos.CalculadoraDescuento;
import com.cafeteria.persistencia.ConexionBD;
import com.cafeteria.vista.VentanaCafeteria;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/* Punto de entrada de la aplicacion de gestion de descuentos de la cafeteria.
Ensambla las capas de modelo, persistencia y vista mediante inyeccion de dependencias.*/

public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            configurarAparienciaSistema();

            CalculadoraDescuento calculadora = new CalculadoraDescuento();
            ConexionBD conexionBD = new ConexionBD();
            VentanaCafeteria ventana = new VentanaCafeteria(calculadora, conexionBD);
            ventana.setVisible(true);
        });
    }

    private static void configurarAparienciaSistema() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }
}
