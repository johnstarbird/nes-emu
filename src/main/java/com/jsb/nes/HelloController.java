package com.jsb.nes;

import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class HelloController {

    @Inject
    @NesModule.Message
    private String message;

    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
//        welcomeText.setText("Welcome to JavaFX Application!");
        welcomeText.setText(message);
    }
}
