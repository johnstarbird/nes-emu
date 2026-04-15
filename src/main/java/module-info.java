module com.jsb.nes {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.guice;
    requires jakarta.inject;

    opens com.jsb.nes to javafx.fxml;
    exports com.jsb.nes;
}