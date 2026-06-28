package com.jsb.nes.controller;

import com.jsb.nes.NesModule.Controller1;
import com.jsb.nes.NesModule.Controller2;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

@Singleton
public class Controllers {
    private final Controller controller1;
    private final Controller controller2;

    @Inject
    public Controllers(@Controller1 Controller controller1, @Controller2 Controller controller2) {
        this.controller1 = controller1;
        this.controller2 = controller2;
    }

    public Controller getController1() {
        return controller1;
    }

    public Controller getController2() {
        return controller2;
    }

    /**
     * Sets the strobe mode for both controllers
     * @param value True to set the strobe, false to clear it.
     */
    public void setStrobe(byte value) {
        boolean enable = (value & 0x01) == 0x01;
        controller1.setStrobe(enable);
        controller2.setStrobe(enable);
    }
}
