package com.jsb.nes.ppu.register;

import com.jsb.nes.common.Register8;
import com.jsb.nes.ppu.register.internal.OamAddress;
import jakarta.inject.Inject;

/**
 * PPU-OAM-DATA register, mapped to $2004 on the CPU bus.  This is a read-write register, but it
 * generally shouldn't be used by the CPU:
 * <p>
 * On read, you typically get leftovers from internal PPU operations.  Apparently, the game "Micro
 * Machines" does this, but I'm not going to try to emulate it.
 * <p>
 * Writing to this register works okay as long as you do it during VBlank.  Outside of VBlank, you'll
 * get some weird effects.  Generally, there isn't enough time during VBlank to write very much, so
 * it's not an effective use of the register anyway.  The recommendation is for emulators to ignore
 * writes during render, but I'm not even going to bother doing that unless it fixes something, and
 * then it had better be for an excellent game.
 * <p>
 * OAM DMA does use this register to write to OAM.  DMA is fast enough that it can write the whole thing
 * during VBlank.  Use DMA for writing OAM and life will be good.
 */
public class PpuOamData extends Register8 {

    private final OamAddress oamAddress;

    @Inject
    public PpuOamData(OamAddress oamAddress) {
        this.oamAddress = oamAddress;
    }

    public int get() {
        return oamAddress.read();
    }

    public void set(int data) {
        oamAddress.writeAndIncrement(data);
    }
}
