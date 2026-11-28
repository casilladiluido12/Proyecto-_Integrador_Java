package com.cafeteria.persistencia;

import com.cafeteria.modelos.ResultadoDescuento;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

/*Gestiona la conexion JDBC a la base de datos local en MySQL y las operaciones basicas de persistencia.*/
public class ConexionBD {

    public static final String URL_DEFECTO =
            "jdbc:mysql://localhost:3306/cafeteria_db"
                    + "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    public static final String USUARIO_DEFECTO = "root";
    public static final String PASSWORD_DEFECTO = "";

    private final String urlConexion;
    private final String usuario;
    private final String password;

    /*Crea la configuracion tomando las variables DB_URL, DB_USER y DB_PASSWORD*/
    public ConexionBD() {
        this(cargarArchivoEnv(".env"));
    }

    private ConexionBD(Map<String, String> envArchivo) {
        this(
                obtenerConfiguracion("DB_URL", envArchivo, URL_DEFECTO),
                obtenerConfiguracion("DB_USER", envArchivo, USUARIO_DEFECTO),
                obtenerConfiguracion("DB_PASSWORD", envArchivo, PASSWORD_DEFECTO)
        );
    }

    public ConexionBD(String urlConexion, String usuario, String password) {
        this.urlConexion = urlConexion;
        this.usuario = usuario;
        this.password = password;
    }

    private static String obtenerConfiguracion(String nombre, Map<String, String> envArchivo, String valorDefecto) {
        String valorSistema = System.getenv(nombre);
        if (valorSistema != null && !valorSistema.trim().isEmpty()) {
            return valorSistema.trim();
        }
        if (envArchivo.containsKey(nombre)) {
            return envArchivo.get(nombre);
        }
        return valorDefecto;
    }

    static Map<String, String> cargarArchivoEnv(String rutaArchivo) {
        Map<String, String> valores = new HashMap<>();
        Path ruta = Paths.get(rutaArchivo);
        if (!Files.isRegularFile(ruta)) {
            return valores;
        }
        try {
            for (String linea : Files.readAllLines(ruta, StandardCharsets.UTF_8)) {
                String limpia = linea.trim();
                if (limpia.isEmpty() || limpia.startsWith("#")) {
                    continue;
                }
                int separador = limpia.indexOf('=');
                if (separador <= 0) {
                    continue;
                }
                String clave = limpia.substring(0, separador).trim();
                String valor = limpiarComillas(limpia.substring(separador + 1).trim());
                valores.put(clave, valor);
            }
        } catch (IOException ignored) {
        }
        return valores;
    }

    private static String limpiarComillas(String valor) {
        if (valor.length() >= 2
                && ((valor.startsWith("\"") && valor.endsWith("\""))
                || (valor.startsWith("'") && valor.endsWith("'")))) {
            return valor.substring(1, valor.length() - 1);
        }
        return valor;
    }

    /*Intenta establecer una conexion con la base de datos MySQL y ejecutar una consulta simple de verificacion.*/
    public String verificarConexion() {
        String sqlCrearTabla = "CREATE TABLE IF NOT EXISTS historial_descuentos ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "monto_original DECIMAL(10,2) NOT NULL, "
                + "descuento DECIMAL(10,2) NOT NULL, "
                + "monto_final DECIMAL(10,2) NOT NULL, "
                + "regla VARCHAR(120) NOT NULL, "
                + "fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

        try (Connection conexion = DriverManager.getConnection(urlConexion, usuario, password);
            Statement sentencia = conexion.createStatement()) {

            sentencia.executeUpdate(sqlCrearTabla);

            try (ResultSet resultado = sentencia.executeQuery("SELECT COUNT(*) FROM historial_descuentos")) {
                int totalRegistros = resultado.next() ? resultado.getInt(1) : 0;
                return "[BD] Conexion exitosa a MySQL (cafeteria_db).\n"
                        + "[BD] Recursos cerrados automaticamente con try-with-resources.\n"
                        + "[BD] Registros en historial_descuentos: " + totalRegistros;
            }
        } catch (SQLException e) {
            return "[BD - ERROR] No fue posible conectar con MySQL.\n"
                    + "Detalle SQLException: " + e.getMessage() + "\n"
                    + "Nota: El calculo de descuentos sigue disponible. Verifique que el servicio MySQL este activo, "
                    + "las credenciales (DB_USER / DB_PASSWORD) y que mysql-connector-j.jar este en el classpath.";
        }
    }

    /*Intenta guardar un calculo de descuento en la base de datos MySQL.*/
    public String registrarDescuento(ResultadoDescuento resultado) {
        String sqlInsertar = "INSERT INTO historial_descuentos "
                + "(monto_original, descuento, monto_final, regla) VALUES (?, ?, ?, ?)";

        try (Connection conexion = DriverManager.getConnection(urlConexion, usuario, password);
            PreparedStatement ps = conexion.prepareStatement(sqlInsertar)) {

            ps.setDouble(1, resultado.getMontoOriginal());
            ps.setDouble(2, resultado.getDescuentoAplicado());
            ps.setDouble(3, resultado.getMontoFinal());
            ps.setString(4, resultado.getNombreRegla());
            ps.executeUpdate();
            return "[BD] Calculo guardado correctamente en MySQL (historial_descuentos).";
        } catch (SQLException e) {
            return "[BD - AVISO] No se registro en BD (SQLException: " + e.getMessage() + ").";
        }
    }
}
