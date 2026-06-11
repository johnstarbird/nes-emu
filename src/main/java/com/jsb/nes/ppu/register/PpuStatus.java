package com.jsb.nes.ppu.register;

import com.jsb.nes.common.BitFields;
import com.jsb.nes.common.BitfieldRegister8;
import com.jsb.nes.ppu.register.internal.RegisterLatch;
import jakarta.inject.Inject;

/**
 * PPU-STATUS register, mapped to $2002 on the CPU bus.  This is a read-only register, so the setters
 * should only be used internally by the PPU
 */
public class PpuStatus extends BitfieldRegister8<PpuStatus.PpuStatusFields> {
    private static int instanceCount = 0;

    private final RegisterLatch registerLatch;

    @Inject
    public PpuStatus(RegisterLatch registerLatch) {
        super(PpuStatusFields.class);
        System.out.printf("Creating instance %d of %s%n", ++instanceCount, getClass().getSimpleName());
        this.registerLatch = registerLatch;
    }

    /**
     * Get the value of the status register.  As side effects, the VBlank bit is cleared, and the write
     * latch for the OAMADDR and PPUSCROLL registers is cleared.
     * @return The value in the PPUSTATUS register before the VBlank flag is cleared.
     */
    @Override
    public int get() {
        int value = super.get();
        registerLatch.clearLatch();
        setVBlank(false);
        return value;
    }


    public void setSpriteOverflow(boolean value) {
        setField(PpuStatusFields.SPRITE_OVERFLOW, value);
    }

    public void setSprite0Hit(boolean value) {
        setField(PpuStatusFields.SPRITE_0_HIT, value);
    }

    public void setVBlank(boolean value) {
        setField(PpuStatusFields.VBLANK, value);
    }

    public enum PpuStatusFields {
        @BitFields.BitField(offset = 5) SPRITE_OVERFLOW, // 1 = more than 8 sprites on one scanline; 0 otherwise
        @BitFields.BitField(offset = 6) SPRITE_0_HIT,    // 1 = sprite 0 pixel collides with background; 0 otherwise
        @BitFields.BitField(offset = 7) VBLANK           // 1 when VBlank starts.  Cleared on register read.
    }
}
