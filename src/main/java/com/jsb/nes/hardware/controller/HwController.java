package com.jsb.nes.hardware.controller;

import com.jsb.nes.controller.ControllerButton;

public interface HwController {

    boolean isPressed(ControllerButton button);
}
