package com.jsb.nes.ppu;

import com.jsb.nes.common.Register;
import com.jsb.nes.ppu.register.PpuCtrl;
import com.jsb.nes.ppu.register.PpuMask;
import com.jsb.nes.ppu.register.PpuOamAddr;
import com.jsb.nes.ppu.register.PpuOamData;
import com.jsb.nes.ppu.register.PpuScroll;
import com.jsb.nes.ppu.register.PpuStatus;
import com.jsb.nes.ppu.register.PpuVramAddr;
import com.jsb.nes.ppu.register.PpuVramData;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

/**
 * Collection of all PPU addresses.  I've left out OAMDMA because its address isn't contiguous with
 * the others, and I've also implemented DMA as its own component.
 */
@Singleton
public class PpuRegisters {

    private static int instanceCount = 0;

    private final PpuCtrl ppuCtrl;
    private final PpuMask ppuMask;
    private final PpuStatus ppuStatus;
    private final PpuOamAddr oamAddr;
    private final PpuOamData oamData;
    private final PpuScroll ppuScroll;
    private final PpuVramAddr vramAddr;
    private final PpuVramData vramData;

    @Inject
    public PpuRegisters(PpuCtrl ppuCtrl, PpuMask ppuMask, PpuStatus ppuStatus, PpuOamAddr oamAddr,
                        PpuOamData oamData, PpuScroll ppuScroll, PpuVramAddr vramAddr, PpuVramData vramData) {
        System.out.printf("Creating instance %d of %s%n", ++instanceCount, getClass().getSimpleName());
        this.ppuCtrl = ppuCtrl;
        this.ppuMask = ppuMask;
        this.ppuStatus = ppuStatus;
        this.oamAddr = oamAddr;
        this.oamData = oamData;
        this.ppuScroll = ppuScroll;
        this.vramAddr = vramAddr;
        this.vramData = vramData;
    }

    public PpuCtrl getPpuCtrl() {
        return ppuCtrl;
    }

    public PpuMask getPpuMask() {
        return ppuMask;
    }

    public PpuStatus getPpuStatus() {
        return ppuStatus;
    }

    public PpuOamAddr getOamAddr() {
        return oamAddr;
    }

    public PpuOamData getOamData() {
        return oamData;
    }

    public PpuScroll getPpuScroll() {
        return ppuScroll;
    }

    public PpuVramAddr getVramAddr() {
        return vramAddr;
    }

    public PpuVramData getVramData() {
        return vramData;
    }

    /**
     * Get PPU register from its address in the CPU mapping.
     * @param registerNum Register number from 0 ($2000) to 7 ($2007).  The caller is responsible for
     *                    translating the actual address and any mirroring to the register number.
     * @return The register
     */
    public Register getPpuRegister(int registerNum) {
        return switch (registerNum) {
            case 0 -> ppuCtrl;
            case 1 -> ppuMask;
            case 2 -> ppuStatus;
            case 3 -> oamAddr;
            case 4 -> oamData;
            case 5 -> ppuScroll;
            case 6 -> vramAddr;
            case 7 -> vramData;
            default -> throw new IllegalArgumentException("Register number invalid: " + registerNum);
        };
    }
}
