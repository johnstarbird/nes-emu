package com.jsb.nes;

import jakarta.inject.Inject;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class NesController {

    @Inject
    @NesModule.Message
    private String message;

    @FXML
    protected void onQuitButtonClick() {
        Platform.exit();
    }
}
