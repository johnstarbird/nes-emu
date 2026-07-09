package com.jsb.nes.ppu.register;

import com.jsb.nes.common.BitFields;
import com.jsb.nes.common.BitfieldRegister8;
import com.jsb.nes.ppu.register.internal.AddressIncrementControl;
import com.jsb.nes.ppu.register.internal.Loopy;
import jakarta.inject.Inject;

/**
 * PPU-CTRL register, mapped to $2000 on the CPU bus.  This implementation allows reading of individual
 * fields, though in reality it is a write-only register.  Field getters should only be used internally
 * by the PPU.
 */
public class PpuCtrl extends BitfieldRegister8<PpuCtrl.PpuCtrlFields> {

    private final AddressIncrementControl addressIncrementControl;
    private final Loopy loopyRegister;

    @Inject
    public PpuCtrl(AddressIncrementControl addressIncrementControl, Loopy loopyRegister) {
        super(PpuCtrlFields.class);
        this.addressIncrementControl = addressIncrementControl;
        this.loopyRegister = loopyRegister;
    }

    /**
     * Get the ID of the base nametable.
     * @return The id from 0-3 of the base nametable.  Values correspond to $2000, $2400,
     * $2800, $2C00 respectively.
     */
    public int getBaseNametableId() {
        return getField(PpuCtrlFields.BASE_NAMETABLE_ID);
    }

    /**
     * Get the increment type of the PPU-ADDR register.
     * @return Value 0 for increment by 1, value 1 for increment by 32.
     */
    public int getVramAddressIncrement() {
        return getField(PpuCtrlFields.VRAM_ADDRESS_INCREMENT);
    }

    /**
     * Get the sprite pattern table ID (base address).  This flag is only valid if the sprite
     * size flag is 0, indicating 8x8 pixel sprites.
     * @return Value 0 for $0000, 1 for $1000
     */
    public int getSpritePatternTableId() {
        return getField(PpuCtrlFields.SPRITE_PATTERN_TABLE);
    }

    /**
     * Get the background pattern table ID (base address).  This flag is only valid if the sprite
     * size flag is 0, indicating 8x8 pixel sprites.
     * @return Value 0 for $0000, 1 for $1000
     */
    public int getBackgroundPatternTableId() {
        return getField(PpuCtrlFields.BACKGROUND_PATTERN_TABLE);
    }

    /**
     * Get the sprite size.
     * @return 0 if 8x8 pixel sprites are used, 1 if 8x16 pixel sprites are used.
     */
    public int getSpriteSize() {
        return getField(PpuCtrlFields.SPRITE_SIZE);
    }

    /**
     * Gets the master/slave select for getting the background color from the EXT pins.  If 0, it
     * reads the value of the pins, which are grounded, yielding 0 (the default black).  If 1, it
     * writes the lower palette nybble to the pins and expects a background from an external source.
     * <br>
     * NEVER set this value to 1.  Doing so may damage the chip, because it will short voltage to
     * ground if the palette nybble is non-zero.  Fortunately, I haven't implemented the hardware
     * damage emulation, so it won't harm anything for now.
     * @return Always returns 0.
     */
    public int getMasterSlaveSelect() {
        return 0;
    }

    /**
     * Return the enable status controlling whether the PPU triggers an NMI to the CPU when the
     * vertical blank starts.
     * @return true if NMI is enabled on VBlank, false if not.
     */
    public boolean isVBlankNmiEnabled() {
        return isField(PpuCtrlFields.VBLANK_NMI_ENABLE);
    }

    /**
     * Set the value of the register.  Update the VRAM address increment handler.
     * @param value New value of the register
     */
    public void set(int value) {
        super.set(value);
        addressIncrementControl.setIncrement(getVramAddressIncrement());
        loopyRegister.updateNametable(getBaseNametableId());
    }

    public enum PpuCtrlFields {
        @BitFields.BitField(offset=0, size = 2) BASE_NAMETABLE_ID, // 0 = $2000, 1 = $2400, 2 = $2800, 3 = $2C00
        @BitFields.BitField(offset=2) VRAM_ADDRESS_INCREMENT,   // 0 = 1 (for across), 1 = 32 (for down)
        @BitFields.BitField(offset=3) SPRITE_PATTERN_TABLE,     // 0 = $0000, 1 = $1000; valid only for 8x8 sprites
        @BitFields.BitField(offset=4) BACKGROUND_PATTERN_TABLE, // 0 = $0000, 1 = $1000
        @BitFields.BitField(offset=5) SPRITE_SIZE,              // 0 = 8x8, 1 = 8x16
        @BitFields.BitField(offset=6) MASTER_SLAVE_SELECT,      // 0 = read BG from ext, 1 = output color on ext
        @BitFields.BitField(offset=7) VBLANK_NMI_ENABLE,       // 0 = disabled, 1 = enabled
    }
}
