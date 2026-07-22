package com.jsb.nes.cpu;

import com.jsb.nes.common.ByteUtil;
import com.jsb.nes.common.events.EventType;
import com.jsb.nes.common.events.messages.OamDmaStartedEvent;
import com.jsb.nes.controller.Controllers;
import com.jsb.nes.ppu.PpuRegisters;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.util.function.BiConsumer;
import java.util.function.Function;

@Singleton
public class CpuMemory {
    // WRAM = Working RAM.  You've got 2 KiB to remember everything you need.
    private static final int WRAM_START = 0x0000;
    private static final int WRAM_END = 0x07FF;
    private static final int WRAM_SIZE = WRAM_END - WRAM_START + 1;

    // WRAM is mirrored three times.  Each of these ranges is equivalent to the real
    // WRAM.  We can just mask off the upper bits to convert the mirrored addresses.
    private static final int WRAM_MIRROR_START = 0x0800;
    private static final int WRAM_MIRROR_END = 0x1FFF;
    private static final int WRAM_MIRROR_MASK = 0x07FF;

    // PPU = Picture Processing Unit.  It has eight mapped registers starting at 0x2000.
    // Then it has a gazillion mirrors every 8 bytes after that.
    private static final int PPU_REGISTER_START = 0x2000;
    private static final int PPU_REGISTER_END = 0x2007;
    private static final int PPU_REGISTER_MIRROR_END = 0x3FFF;

    //  The PPU has a mapped register that triggers DMA to OAM (Object Attribute Memory)
    private static final int PPU_OAM_DMA = 0x4014;

    // APU = Audio Processing Unit
    private static final int APU_REGISTER_START = 0x4000;
    private static final int APU_REGISTER_END = 0x4013;
    private static final int APU_STATUS = 0x4015;   // For read only
    private static final int APU_CONTROL = 0x4015;  // For write only
    private static final int APU_FRAME_COUNTER = 0x4017;

    // The two hardware controllers.  Yes, controller 2 shares an address with the APU
    // Frame Counter.  The controller is read-only, and the frame counter is write-only.
    private static final int CONTROLLER1_ADDR = 0x4016;
    private static final int CONTROLLER2_ADDR = 0x4017;

    // The top bits of the controller output are not driven by the controllers, and usually
    // contain whatever was on the bus before that.  It's usually 0x40, which some poorly
    // written games require.
    private static final int TOP_CONTROLLER_BITS = 0x40;

    // The rest of the memory is mapped to the cartridge.  The cartridge has a bit of
    // hardware called a mapper that handles its internal ROMs and RAMs.  It can be a
    // straightforward mapping, or use pages to provide as much data as it needs to.
    private static final int CARTRIDGE_START = 0x4020;
    private static final int CARTRIDGE_END = 0xFFFF;
    private static final int CARTRIDGE_SIZE = CARTRIDGE_END - CARTRIDGE_START + 1;

    private final byte[] wram = new byte[WRAM_SIZE];

    // Functions to read and write PRG ROM/RAM, courtesy of the mapper
    private Function<Integer, Byte> prgRead;
    private BiConsumer<Integer, Byte> prgWrite;

    // Dependencies
    private final PpuRegisters ppuRegisters;
    private final Controllers controllers;
    private final ByteUtil byteUtil;

    @Inject
    public CpuMemory(PpuRegisters ppuRegisters, Controllers controllers, ByteUtil byteUtil) {
        this.controllers = controllers;
        this.ppuRegisters = ppuRegisters;
        this.byteUtil = byteUtil;
    }

    void setPrgHandlers(Function<Integer, Byte> prgRead, BiConsumer<Integer, Byte> prgWrite) {
        this.prgRead = prgRead;
        this.prgWrite = prgWrite;
    }

    /**
     * Read an address from the memory space.  If the caller attempts to read an unmapped
     * address, just return 0.
     *
     * @param address Address of the memory space from 0x0000 to 0xFFFF
     * @return Value from that address, either real memory or mapped.
     */
    public byte read(int address) {

        // Working RAM and its mirrors.
        if (address >= WRAM_START && address <= WRAM_MIRROR_END) {
            return wram[address & WRAM_MIRROR_MASK];
        }

        if (address >= PPU_REGISTER_START && address <= PPU_REGISTER_MIRROR_END) {
            return (byte) ppuRegisters.getPpuRegister(address & 0x0007).get();
        }

        if (address == CONTROLLER1_ADDR) {
            return (byte) (TOP_CONTROLLER_BITS | (controllers.getController1().isCurrentButtonPressed() ? 1 : 0));
        }

        if (address == CONTROLLER2_ADDR) {
            return (byte) (TOP_CONTROLLER_BITS | (controllers.getController2().isCurrentButtonPressed() ? 1 : 0));
        }

        if (address >= CARTRIDGE_START) {   // CARTRIDGE_END is end of addressable memory
            return prgRead.apply(address);
        }

        return 0;
    }

    /**
     * Convenience method to read an address as an unsigned int
     * @param address Address to read
     * @return Byte value at the address, converted to unsigned int.
     */
    public int readUnsigned(int address) {
        return byteUtil.toUInt(read(address));
    }

    /**
     * Write a value to an address in memory space.  If unmapped, do nothing.
     * @param address Address to write to.
     * @param value Value to write.
     */
    public void write(int address, byte value) {
        // Working RAM and its mirrors.
        if (address >= WRAM_START && address <= WRAM_MIRROR_END) {
            wram[address & WRAM_MIRROR_MASK] = value;
        } else if (address == PPU_OAM_DMA) {
            OamDmaStartedEvent event = new OamDmaStartedEvent();
            event.page = value;
            EventType.OAM_DMA_STARTED.notify(event);
        } else if (address >= PPU_REGISTER_START && address <= PPU_REGISTER_MIRROR_END) {
            ppuRegisters.getPpuRegister(address & 0x0007).set(byteUtil.toUInt(value));
        } else if (address == CONTROLLER1_ADDR) {
            controllers.setStrobe(value);
        } else if (address >= CARTRIDGE_START) {   // CARTRIDGE_END is end of addressable memory
            prgWrite.accept(address, value);
        }

    }
}
