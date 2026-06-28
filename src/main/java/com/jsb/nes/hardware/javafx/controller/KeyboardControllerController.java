package com.jsb.nes.hardware.javafx.controller;

import jakarta.inject.Singleton;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;

import java.util.EnumSet;
import java.util.Set;

@Singleton
public class KeyboardControllerController {

    @FXML
    private AnchorPane dummyPane;

    private Scene scene;
    private final Set<KeyCode> pressedKeys = EnumSet.noneOf(KeyCode.class);

    public void initialize() {
        // Scene is not set when this method is called.  Instead, observe the scene property.
        // When the scene becomes set, install the event filter.
        dummyPane.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) {
                scene = newScene;
                scene.addEventFilter(KeyEvent.KEY_PRESSED, this::keyPressed);
                scene.addEventFilter(KeyEvent.KEY_RELEASED, this::keyReleased);
            }
        });
    }

    private void keyPressed(KeyEvent keyEvent) {
        pressedKeys.add(keyEvent.getCode());
    }

    private void keyReleased(KeyEvent keyEvent) {
        pressedKeys.remove(keyEvent.getCode());
    }

    public boolean isPressed(KeyCode key) {
        return pressedKeys.contains(key);
    }
}
