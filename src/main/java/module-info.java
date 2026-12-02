module org.ceirosdev.pixelstock {

    requires javafx.controls;
    requires javafx.fxml;

    opens org.ceirosdev.pixelstock to javafx.fxml;
    opens org.ceirosdev.pixelstock.controlador to javafx.fxml;

    exports org.ceirosdev.pixelstock;
    exports org.ceirosdev.pixelstock.controlador;
}
