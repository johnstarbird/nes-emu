package com.jsb.nes.hardware.javafx.controller;

import com.jsb.nes.hardware.controller.HwController;
import com.jsb.nes.controller.ControllerButton;
import javafx.scene.input.KeyCode;

import java.util.EnumMap;
import java.util.Map;

public class KeyboardController implements HwController {

    private final KeyboardControllerController keyboardControllerController;

    private Map<ControllerButton, KeyCode> keyMap = new EnumMap<>(ControllerButton.class);

    public KeyboardController(Map<ControllerButton, KeyCode> defaultMap,
                              KeyboardControllerController keyboardControllerController) {
        this.keyboardControllerController = keyboardControllerController;
        keyMap.putAll(defaultMap);
    }

    public boolean isPressed(ControllerButton button) {
        return keyboardControllerController.isPressed(keyMap.get(button));
    }

    // TODO: Add code to allow remapping keyboard
}
