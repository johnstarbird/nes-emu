package com.jsb.nes.ppu.register.internal;

import com.jsb.nes.common.exception.NesException;
import jakarta.inject.Singleton;

/**
 * Common class for handling address increment of the PPU-ADDR register.  The flag is set and cleared
 * in the PPU-CTRL register, but used after writing to the PPU-DATA register.  Writing causes the
 * PPU-ADDR register to increment automatically by 1 if writing horizontally across the screen, or
 * by 32 if writing vertically down.
 */
@Singleton
public class AddressIncrementControl {
    private static int instanceCount = 0;

    public static final int HORIZONTAL_INCREMENT = 1;
    public static final int VERTICAL_INCREMENT = 32;

    private int increment;
    private int incrementAmount;

    public AddressIncrementControl() {
        System.out.printf("Creating instance %d of %s%n", ++instanceCount, getClass().getSimpleName());
    }

    /**
     * Set the increment value from the PPU-CTRL register.  It should only ever be called by the
     * PPU-CTRL register itself.  Value of 0 means 1, value of 1 means 32.
     * @param increment Value 0 or 1 corresponding to the PPU-CTRL
     * {@link com.jsb.nes.ppu.register.PpuCtrl.PpuCtrlFields#VRAM_ADDRESS_INCREMENT} flag.
     */
    public void setIncrement(int increment) {
        if (increment != 0 && increment != 1) {
            throw new NesException("Unexpected increment value %d".formatted(increment));
        }
        this.increment = increment;
        this.incrementAmount = increment == 0 ? HORIZONTAL_INCREMENT : VERTICAL_INCREMENT;
    }

    /**
     * Get the value of the increment value from the PPU-CTRL register.
     * @return Value of 0 or 1.
     */
    public int getIncrement() {
        return increment;
    }

    /**
     * Convenience method to get the actual increment amount.
     * @return Amount of increment:  1 if the increment value is 0, or 32 if it is 1.
     */
    public int getIncrementAmount() {
        return incrementAmount;
    }
}
