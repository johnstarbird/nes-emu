package com.jsb.nes.controller;

import com.jsb.nes.hardware.controller.HwController;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

@Singleton
public class Controller {

    private final HwController hwController;

    private boolean isStrobe;
    private ControllerButton currentButton;

    @Inject
    public Controller(HwController hwController) {
        this.hwController = hwController;
        isStrobe = false;
        currentButton = ControllerButton.getFirst();
    }

    /**
     * The controller is sending the data for one button at a time down its serial connection.
     * Return the bit it's currently pointing to and advance the counter.  If it's in strobe
     * mode, the data is constantly reloading and resetting to the first bit.
     * @return True if the button is currently being pressed, false otherwise.  If all buttons
     *  have been read and the counter has not been reset by enabling strobe, result is always true.
     */
    public boolean isCurrentButtonPressed() {
        if (currentButton == ControllerButton.END_OF_BUTTON_LIST) {
            return true;
        }

        boolean result = hwController.isPressed(currentButton);
        currentButton = isStrobe ? ControllerButton.getFirst() : currentButton.getNext();
        return result;
    }

    /**
     * Set the strobe mode
     * @param enable If enable is true, enable strobe mode; otherwise, disable it.
     */
    public void setStrobe(boolean enable) {
        if (enable) {
            currentButton = ControllerButton.getFirst();
        }
        isStrobe = enable;
    }
}
