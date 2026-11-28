package com.cafeteria.vista;

import com.cafeteria.modelos.Bebida;
import com.cafeteria.modelos.CalculadoraDescuento;
import com.cafeteria.modelos.Comida;
import com.cafeteria.modelos.Producto;
import com.cafeteria.modelos.ReglaDescuento;
import com.cafeteria.modelos.ResultadoDescuento;
import com.cafeteria.persistencia.ConexionBD;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Locale;

/**
 * Interfaz grafica principal en Swing para gestionar los descuentos de pedidos de la cafeteria.
 *
 * Mantiene bajo acoplamiento delegando la logica de negocio a {@link CalculadoraDescuento}
 * y la persistencia a {@link ConexionBD}.
 */
public final class VentanaCafeteria extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient CalculadoraDescuento calculadora;
    private final transient ConexionBD conexionBD;

    private JComboBox<Producto> cmbProductos;
    private JComboBox<String> cmbReglas;
    private JTextField txtMontoTotal;
    private JButton btnAgregarProducto;
    private JButton btnCalcular;
    private JButton btnLimpiar;
    private JTextArea txtAreaResultado;

    public VentanaCafeteria(CalculadoraDescuento calculadora, ConexionBD conexionBD) {
        super("Cafeteria - Gestion de Descuentos");
        this.calculadora = calculadora;
        this.conexionBD = conexionBD;

        inicializarComponentes();
        configurarEventos();
        verificarConexionInicial();
    }

    private void inicializarComponentes() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(620, 440));
        setLocationRelativeTo(null);

        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // Panel superior con controles de entrada
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos del Pedido"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 0: Catalogo opcional de productos (demuestra herencia y polimorfismo)
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Catalogo (opcional):"), gbc);

        cmbProductos = new JComboBox<>(crearCatalogoInicial());
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panelFormulario.add(cmbProductos, gbc);

        btnAgregarProducto = new JButton("Agregar al monto");
        gbc.gridx = 2;
        gbc.weightx = 0.0;
        panelFormulario.add(btnAgregarProducto, gbc);

        // Fila 1: Seleccion de regla de descuento (demuestra OCP + lambdas)
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Regla de descuento:"), gbc);

        cmbReglas = new JComboBox<>(new String[]{
                "Estandar (> $10: 15%, <= $10: 0%)",
                "Cliente Frecuente (> $25: 25%, <= $25: 10%)"
        });
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        panelFormulario.add(cmbReglas, gbc);
        gbc.gridwidth = 1;

        // Fila 2: Monto total (JTextField requerido) y boton Calcular Descuento (JButton requerido)
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Monto total ($):"), gbc);

        txtMontoTotal = new JTextField(12);
        txtMontoTotal.setToolTipText("Ingrese el monto total del pedido, por ejemplo 15.00");
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panelFormulario.add(txtMontoTotal, gbc);

        JPanel panelBotones = new JPanel(new GridBagLayout());
        GridBagConstraints gbcBtn = new GridBagConstraints();
        gbcBtn.insets = new Insets(0, 0, 0, 6);
        btnCalcular = new JButton("Calcular Descuento");
        panelBotones.add(btnCalcular, gbcBtn);

        gbcBtn.insets = new Insets(0, 0, 0, 0);
        btnLimpiar = new JButton("Limpiar");
        panelBotones.add(btnLimpiar, gbcBtn);

        gbc.gridx = 2;
        gbc.weightx = 0.0;
        panelFormulario.add(panelBotones, gbc);

        // Area de salida (JTextArea requerido)
        txtAreaResultado = new JTextArea(12, 48);
        txtAreaResultado.setEditable(false);
        txtAreaResultado.setLineWrap(true);
        txtAreaResultado.setWrapStyleWord(true);
        txtAreaResultado.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JScrollPane scrollResultado = new JScrollPane(txtAreaResultado);
        scrollResultado.setBorder(BorderFactory.createTitledBorder("Resultados y Estado de Conexion BD"));

        panelPrincipal.add(panelFormulario, BorderLayout.NORTH);
        panelPrincipal.add(scrollResultado, BorderLayout.CENTER);

        setContentPane(panelPrincipal);
        pack();
    }

    private Producto[] crearCatalogoInicial() {
        return new Producto[]{
                new Bebida("Cafe Americano", 3.50, "Mediana"),
                new Bebida("Capuchino", 4.50, "Grande"),
                new Comida("Croissant de Mantequilla", 3.00, false),
                new Comida("Sandwich Artesanal", 6.50, true)
        };
    }

    private void configurarEventos() {
        // Evento requerido: 1. Obtener monto del JTextField. 2. Aplicar logica lambda. 3. Mostrar monto final.
        btnCalcular.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                procesarCalculoDescuento();
            }
        });

        // Permite presionar Enter en el campo de texto para calcular directamente
        txtMontoTotal.addActionListener(e -> procesarCalculoDescuento());

        btnAgregarProducto.addActionListener(e -> agregarProductoAlMonto());

        btnLimpiar.addActionListener(e -> {
            txtMontoTotal.setText("");
            txtAreaResultado.setText("");
            verificarConexionInicial();
        });
    }

    private void verificarConexionInicial() {
        String mensajeConexion = conexionBD.verificarConexion();
        agregarMensaje("=== INICIO DE APLICACION ===\n" + mensajeConexion + "\n");
    }

    private void agregarProductoAlMonto() {
        Producto seleccionado = (Producto) cmbProductos.getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        double montoActual = 0.0;
        String textoActual = txtMontoTotal.getText().trim().replace(',', '.');
        if (!textoActual.isEmpty()) {
            try {
                montoActual = Double.parseDouble(textoActual);
            } catch (NumberFormatException ex) {
                agregarMensaje("[VALIDACION] El monto actual no es valido; se reinicia con el producto seleccionado.\n");
            }
        }
        double precioProducto = seleccionado.calcularPrecioFinal();
        double nuevoMonto = montoActual + precioProducto;
        txtMontoTotal.setText(String.format(Locale.US, "%.2f", nuevoMonto));
        agregarMensaje(String.format(Locale.US,
                "[PEDIDO] Agregado: %s -> Subtotal acumulado: $%.2f%n",
                seleccionado, nuevoMonto));
    }

    private void procesarCalculoDescuento() {
        String entrada = txtMontoTotal.getText().trim().replace(',', '.');
        if (entrada.isEmpty()) {
            agregarMensaje("[ERROR] Por favor ingrese un monto total antes de calcular.\n");
            return;
        }

        double montoTotal;
        try {
            montoTotal = Double.parseDouble(entrada);
        } catch (NumberFormatException ex) {
            agregarMensaje("[ERROR] Formato invalido: '" + entrada + "'. Ingrese un valor numerico.\n");
            return;
        }

        if (montoTotal < 0) {
            agregarMensaje("[ERROR] El monto total no puede ser negativo.\n");
            return;
        }

        ReglaDescuento reglaSeleccionada;
        String descripcionRegla = (String) cmbReglas.getSelectedItem();
        if (cmbReglas.getSelectedIndex() == 1) {
            reglaSeleccionada = CalculadoraDescuento.REGLA_CLIENTE_FRECUENTE;
        } else {
            reglaSeleccionada = CalculadoraDescuento.REGLA_ESTANDAR;
        }

        ResultadoDescuento resultado = calculadora.calcularConRegla(montoTotal, reglaSeleccionada, descripcionRegla);
        String estadoPersistencia = conexionBD.registrarDescuento(resultado);

        String resumen = String.format(Locale.US,
                "--------------------------------------------%n"
                        + "Regla aplicada : %s%n"
                        + "Monto original : $%.2f%n"
                        + "Descuento      : -$%.2f%n"
                        + "MONTO FINAL    : $%.2f%n"
                        + "%s%n"
                        + "--------------------------------------------%n",
                resultado.getNombreRegla(),
                resultado.getMontoOriginal(),
                resultado.getDescuentoAplicado(),
                resultado.getMontoFinal(),
                estadoPersistencia);

        agregarMensaje(resumen);
    }

    private void agregarMensaje(String texto) {
        txtAreaResultado.append(texto);
        txtAreaResultado.setCaretPosition(txtAreaResultado.getDocument().getLength());
    }
}
