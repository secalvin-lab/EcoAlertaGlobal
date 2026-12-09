module cl.ecoalerta.ecoalertaglobal {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.ecoalerta.ecoalertaglobal to javafx.fxml;
    opens cl.ecoalerta.ecoalertaglobal.controlador to javafx.fxml;
    opens cl.ecoalerta.ecoalertaglobal.modelo to javafx.base;

    exports cl.ecoalerta.ecoalertaglobal;
    exports cl.ecoalerta.ecoalertaglobal.modelo;
    exports cl.ecoalerta.ecoalertaglobal.controlador;
    exports cl.ecoalerta.ecoalertaglobal.persistencia;
}