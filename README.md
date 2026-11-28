# Proyecto Integrador Java - Gestión de Descuentos de Cafetería

Aplicación de escritorio en **Java** desarrollada para la Actividad Evaluativa 4 de **Programación Orientada a Objetos II**. Integra diseño orientado a objetos, programación funcional, control de versiones con Git, interfaz gráfica en Swing y conexión a base de datos mediante JDBC.

---

## Arquitectura del Proyecto

El código se organiza por responsabilidades para garantizar **alta cohesión y bajo acoplamiento** (la lógica de negocio y la persistencia están completamente desacopladas de la interfaz gráfica):

```text
src/
└── com/cafeteria/
    ├── App.java                          # Punto de entrada e inyección de dependencias
    ├── modelos/                          # Unidad I y II: POO, SOLID (OCP) y Programación Funcional
    │   ├── Producto.java                 # Clase base abstracta
    │   ├── Bebida.java                   # Subclase de Producto (herencia y polimorfismo)
    │   ├── Comida.java                   # Subclase de Producto (herencia y polimorfismo)
    │   ├── ReglaDescuento.java           # @FunctionalInterface para estrategias de descuento
    │   ├── ResultadoDescuento.java       # DTO inmutable con el resultado del cálculo
    │   └── CalculadoraDescuento.java     # Motor de cálculo abierto a extensión (OCP) con lambdas
    ├── persistencia/                     # Unidad III: JDBC y manejo de excepciones
    │   └── ConexionBD.java               # Conexión MySQL con try-with-resources y SQLException
    └── vista/                            # Unidad III: Interfaz Gráfica Swing y eventos
        └── VentanaCafeteria.java         # JFrame, JPanel, JTextField, JButton y JTextArea
db/
└── Script_inicial.sql                    # Script SQL opcional para crear base de datos y tabla en MySQL
```

---

## Diagrama de Clases (UML)

```mermaid
classDiagram
    class Producto {
        <<abstract>>
        -String nombre
        -double precioBase
        +getNombre() String
        +getPrecioBase() double
        +calcularPrecioFinal()* double
        +getCategoria()* String
    }

    class Bebida {
        -String tamanio
        +getTamanio() String
        +calcularPrecioFinal() double
        +getCategoria() String
    }

    class Comida {
        -boolean esCaliente
        +isEsCaliente() boolean
        +calcularPrecioFinal() double
        +getCategoria() String
    }

    class ReglaDescuento {
        <<interface>>
        <<FunctionalInterface>>
        +calcularDescuento(double montoTotal) double
    }

    class ResultadoDescuento {
        -double montoOriginal
        -double descuentoAplicado
        -double montoFinal
        -String nombreRegla
        +getMontoOriginal() double
        +getDescuentoAplicado() double
        +getMontoFinal() double
        +getNombreRegla() String
    }

    class CalculadoraDescuento {
        +REGLA_ESTANDAR$ ReglaDescuento
        +REGLA_CLIENTE_FRECUENTE$ ReglaDescuento
        -ReglaDescuento reglaActiva
        +calcular(double montoTotal) ResultadoDescuento
        +calcularConRegla(double, ReglaDescuento, String) ResultadoDescuento
    }

    class ConexionBD {
        +URL_DEFECTO$ String
        +USUARIO_DEFECTO$ String
        -String urlConexion
        -String usuario
        -String password
        +verificarConexion() String
        +registrarDescuento(ResultadoDescuento) String
    }

    class VentanaCafeteria {
        -CalculadoraDescuento calculadora
        -ConexionBD conexionBD
        -JTextField txtMontoTotal
        -JButton btnCalcular
        -JTextArea txtAreaResultado
    }

    Producto <|-- Bebida
    Producto <|-- Comida
    CalculadoraDescuento --> ReglaDescuento : usa (OCP)
    CalculadoraDescuento ..> ResultadoDescuento : crea
    ConexionBD ..> ResultadoDescuento : persiste
    VentanaCafeteria --> CalculadoraDescuento : delega lógica
    VentanaCafeteria --> ConexionBD : consulta/registra
    VentanaCafeteria ..> Producto : muestra catálogo
```

---

## Cumplimiento de Requisitos por Unidad

### 1. Diseño y Estructura (Unidad I)
- **Herencia y polimorfismo:** `Bebida` y `Comida` heredan de `Producto` y sobrescriben `calcularPrecioFinal()` y `getCategoria()`.
- **Principio SOLID (Abierto/Cerrado - OCP):** `CalculadoraDescuento` depende de la abstracción `ReglaDescuento`. Se pueden añadir nuevas reglas de descuento (mediante clases o expresiones lambda) sin modificar el código existente.
- **Alta cohesión y bajo acoplamiento:** El paquete `modelos` no importa ninguna clase de `javax.swing` ni `java.sql`.

### 2. Lógica y Versiones (Unidad II)
- **Interfaz funcional:** `ReglaDescuento` anotada con `@FunctionalInterface`.
- **Expresión lambda:**
  ```java
  ReglaDescuento REGLA_ESTANDAR = montoTotal -> (montoTotal > 10.0) ? montoTotal * 0.15 : 0.0;
  ```
- **Control de versiones (Git):** Historial con commits semánticos incrementales por módulo (modelo, lógica funcional, persistencia JDBC, vista Swing y documentación).

### 3. Interfaz y Persistencia (Unidad III)
- **GUI en Swing:** `VentanaCafeteria` (`JFrame` + `JPanel`) con `JTextField` para el monto total, `JButton("Calcular Descuento")` y `JTextArea` para resultados y mensajes de conexión.
- **JDBC y excepciones (MySQL):** `ConexionBD` intenta conectarse a MySQL (`jdbc:mysql://localhost:3306/cafeteria_db`) al iniciar la aplicación usando `try-with-resources` para garantizar el cierre automático de `Connection`, `Statement`, `PreparedStatement` y `ResultSet`, capturando `SQLException` y mostrando un mensaje claro en el `JTextArea` si ocurre un error. Las credenciales se leen desde variables de entorno (`DB_URL`, `DB_USER`, `DB_PASSWORD`) o desde un archivo local `.env` (ignorado en `.gitignore` para no exponer contraseñas; usa `.env.example` como plantilla).
- **Eventos:** El `ActionListener` del botón lee el monto del `JTextField`, aplica la expresión lambda mediante `CalculadoraDescuento` y muestra el monto final en el `JTextArea`.

---

## Compilación y Ejecución

Requisitos: **JDK 11 o superior** (probado con JDK 25) y **MySQL** (opcionalmente con el driver `mysql-connector-j.jar`).

### Compilar (PowerShell)
```powershell
mkdir -Force bin | Out-Null
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d bin $files
```

### Ejecutar con conexión real a MySQL
1. Descarga el driver oficial **MySQL Connector/J** (`mysql-connector-j-x.x.x.jar`) y colócalo en una carpeta `lib/` dentro del proyecto (los archivos `.jar` están ignorados en `.gitignore`).
2. Opcionalmente ejecuta `db/Script_inicial.sql` en tu servidor MySQL (la aplicación también intenta crear `cafeteria_db` y la tabla automáticamente).
3. Crea un archivo `.env` en la raíz del proyecto a partir de `.env.example` con tu usuario y contraseña de MySQL:
```env
DB_URL=jdbc:mysql://localhost:3306/cafeteria_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USER=root
DB_PASSWORD=tu_password
```
4. Ejecuta la aplicación desde VS Code (**Run Java**) o desde PowerShell:
```powershell
java -cp "bin;lib\*" com.cafeteria.App
```

### Ejecutar sin driver externo (para probar el manejo de `SQLException`)
```powershell
java -cp bin com.cafeteria.App
```
> Sin el driver en el classpath (o con el servicio MySQL detenido), la aplicación captura la `SQLException` de forma controlada, muestra el error en el `JTextArea` y permite seguir calculando descuentos normalmente.
