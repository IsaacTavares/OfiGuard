module org.example.ofiguard {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;
    requires java.sql;
    requires java.desktop;
    requires jbcrypt;
    requires eu.hansolo.toolbox;

    opens ofiguard to javafx.fxml;
    exports ofiguard;
    exports ofiguard.Controllers;
    opens ofiguard.Controllers to javafx.fxml;
}