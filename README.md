# Taller Mecánico

Aplicación de escritorio para administrar los clientes, vehículos y órdenes de trabajo de un taller mecánico.

Evaluación Final Transversal - DSY1102 Programación Orientada a Objetos
Autor: Nicolás Díaz

## Tecnologías

Java 17, JavaFX 21, Maven, MySQL (XAMPP) y JDBC.

## Cómo ejecutar

1. Encender MySQL en XAMPP.
2. En phpMyAdmin, importar `database/taller_mecanico.sql`.
3. Abrir la carpeta del proyecto en IntelliJ IDEA o NetBeans.
4. Ejecutar la clase `App`, o el comando `mvn clean javafx:run`.

La conexión usa el usuario `root` sin clave. Se cambia en `util/ConexionBD.java`.

## Estructura

| Paquete | Responsabilidad |
|---|---|
| `model` | Clases del negocio: Cliente, Vehiculo (Auto, Moto, Camioneta) y OrdenTrabajo |
| `view` | Pantallas en archivos FXML |
| `controller` | Responden a las acciones del usuario |
| `repository` | Centraliza las operaciones y las reglas del negocio |
| `dao` | Acceso a MySQL con sentencias parametrizadas |
| `util` | Conexión, validaciones y formato |

El modelo entidad-relación está en `docs/MER_TallerMecanico.png`.
