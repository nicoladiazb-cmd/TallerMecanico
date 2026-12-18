/** Declara los modulos que necesita la aplicacion para funcionar. */
module cl.duoc.taller {
    requires javafx.controls;   // ventanas, botones y tablas
    requires javafx.fxml;       // carga de las vistas .fxml
    requires java.sql;          // JDBC

    // JavaFX necesita entrar a estos paquetes por reflexion:
    opens cl.duoc.taller.controller to javafx.fxml;  // para inyectar los @FXML
    opens cl.duoc.taller.model to javafx.base;       // para leer los getters en las tablas

    exports cl.duoc.taller;
}
