package com.jsb.nes.cartridge.mapper;

import com.jsb.nes.cartridge.Mapper;
import com.jsb.nes.cartridge.mapper.common.MemoryBankMapper;
import com.jsb.nes.common.BitFields;
import com.jsb.nes.common.events.EventType;
import com.jsb.nes.common.events.messages.SetMirroringEvent;
import com.jsb.nes.ppu.NameTableMirror;

import static com.jsb.nes.cartridge.mapper.common.MemoryBankMapper.*;

public class Mapper1_MMC1 extends Mapper {

    // Constants used to decode the write address to determine which register to write
    // into.  Bits 13 and 14 are the only relevant bits.
    private static final int WRITE_SELECT_MASK = 0b0110_0000_0000_0000;
    private static final int CONTROL_REGISTER_SELECT = 0b0000_0000_0000_0000;
    private static final int CHR0_BANK_SELECT = 0b0010_0000_0000_0000;
    private static final int CHR1_BANK_SELECT = 0b0100_0000_0000_0000;
    private static final int PRG_BANK_SELECT = 0b0110_0000_0000_0000;

    // Constants used for memory mapping
    private static final String CHR_REGISTER0 = "CHR 0 bank select";
    private static final String CHR_REGISTER1 = "CHR 1 bank select";
    private static final String PRG_REGISTER = "PRG bank select";

    // The shift register for writing to one of the other registers above.  The register
    // is five bits wide, and written one bit at a time, starting with MSB.
    private static final int SHIFT_REGISTER_SIZE = 5;
    private static final int SHIFT_REGISTER_VALUE_BIT = 0b0000_0001;
    private static final int SHIFT_REGISTER_RESET_BIT = 0b1000_0000;

    // Nametable mirroring select values from the control register
    private static final int NAMETABLE_MIRROR_1SCREEN_LOWER = 0b00;
    private static final int NAMETABLE_MIRROR_1SCREEN_UPPER = 0b01;
    private static final int NAMETABLE_MIRROR_VERTICAL = 0b10;
    private static final int NAMETABLE_MIRROR_HORIZONTAL = 0b11;

    private byte[] prgMemory;
    private byte[] chrMemory;
    private byte[] prgRam;
    private boolean isPrgRamDisabled;

    private MemoryBankMapper chrMapperMode1, chrMapperMode2, currentChrMapperMode;
    private MemoryBankMapper prgMapperMode1, prgMapperMode2, prgMapperMode3, currentPrgMapperMode;

    private int shiftRegister;
    private int shiftCount;

    private final BitFields<CtrlFields> ctrlFields = new BitFields<>(CtrlFields.class);
    private final BitFields<PrgRegister> prgRegisterFields = new BitFields<>(PrgRegister.class);

    public void load(byte[] prgMemory, byte[] chrMemory) {
        this.prgMemory = prgMemory;
        if (chrMemory.length == 0) {
            this.chrMemory = new byte[CHR_RAM_SIZE];
        } else {
            this.chrMemory = chrMemory;
        }

        // Not necessarily present and enabled, but assume it is for safety
        prgRam = new byte[PRG_RAM_SIZE];
        isPrgRamDisabled = false;

        createSegmentMappers();
        resetShiftRegister();
    }

    private void createSegmentMappers() {
        //           $0000   $0400   $0800   $0C00   $1000   $1400   $1800   $1C00
        //         +---------------------------------------------------------------+
        //  C=0:   |                            <$A000>                            |
        //         +---------------------------------------------------------------+
        //  C=1:   |             $A000             |             $C000             |
        //         +-------------------------------+-------------------------------+
        chrMapperMode1 = new MemoryBankMapper(chrMemory.length, CHR_4K_PAGESIZE, new VirtualSegment[]{
                VirtualSegment.createDynamicSegment(0x2000, CHR_REGISTER0)
        });
        chrMapperMode2 = new MemoryBankMapper(chrMemory.length, CHR_4K_PAGESIZE, new VirtualSegment[]{
                VirtualSegment.createDynamicSegment(0x1000, CHR_REGISTER0),
                VirtualSegment.createDynamicSegment(0x1000, CHR_REGISTER1)
        });
        currentChrMapperMode = chrMapperMode1;  // I don't know if it's true, but it's still better than null

        //               $8000   $A000   $C000   $E000
        //             +-------------------------------+
        //  P=0:       |            <$E000>            |
        //             +-------------------------------+
        //  P=1, S=0:  |     { 0 }     |     $E000     |
        //             +---------------+---------------+
        //  P=1, S=1:  |     $E000     |     {$0F}     |
        //             +---------------+---------------+
        prgMapperMode1 = new MemoryBankMapper(prgMemory.length, PRG_16K_PAGESIZE, new VirtualSegment[]{
                VirtualSegment.createDynamicSegment(0x8000, PRG_REGISTER)
        });
        prgMapperMode2 = new MemoryBankMapper(prgMemory.length, PRG_16K_PAGESIZE, new VirtualSegment[]{
                VirtualSegment.createFixedSegment(0x4000, 0),
                VirtualSegment.createDynamicSegment(0x4000, PRG_REGISTER)
        });
        prgMapperMode3 = new MemoryBankMapper(prgMemory.length, PRG_16K_PAGESIZE, new VirtualSegment[]{
                VirtualSegment.createDynamicSegment(0x4000, PRG_REGISTER),
                VirtualSegment.createFixedSegment(0x4000, -1)
        });
        currentPrgMapperMode = prgMapperMode3;  // Generally believed to be what happens on startup
    }

    @Override
    public byte prgRead(int address) {
        if (address >= PRG_RAM_START && address <= PRG_RAM_END) {
            return isPrgRamDisabled ? 0 : prgRam[address - PRG_RAM_START];
        }

        // PRG_END is highest address, so no need to check upper range
        if (address >= PRG_START) {
            int physAddress = currentPrgMapperMode.mapAddress(address - PRG_START);
            return prgMemory[physAddress];
        }

        return 0;
    }

    @Override
    public void prgWrite(int address, byte value) {
        if (address >= PRG_RAM_START && address <= PRG_RAM_END) {
            if (!isPrgRamDisabled) {
                prgRam[address - PRG_RAM_START] = value;
            }
        } else if (address >= PRG_START) {
            writeShiftRegister(address, value);
        }
    }

    @Override
    public int chrRead(int address) {
        int physAddress = currentChrMapperMode.mapAddress(address);
        return (int) chrMemory[physAddress] & 0xFF;
    }

    @Override
    public void chrWrite(int address, int value) {
        int physAddress = currentChrMapperMode.mapAddress(address);
        chrMemory[physAddress] = (byte) (value & 0xFF);
    }

    private void writeShiftRegister(int address, byte value) {
        if ((value & SHIFT_REGISTER_RESET_BIT) != 0) {
            resetShiftRegister();
            currentPrgMapperMode = prgMapperMode3;
        } else {
            shiftRegister |= (value & SHIFT_REGISTER_VALUE_BIT) << shiftCount++;
            if (shiftCount == SHIFT_REGISTER_SIZE) {
                switch (address & WRITE_SELECT_MASK) {
                    case CONTROL_REGISTER_SELECT -> writeControlRegister(shiftRegister);
                    case CHR0_BANK_SELECT -> {
                        chrMapperMode1.updateRegister(CHR_REGISTER0, shiftRegister);
                        chrMapperMode2.updateRegister(CHR_REGISTER0, shiftRegister);
                    }
                    case CHR1_BANK_SELECT -> {
                        chrMapperMode2.updateRegister(CHR_REGISTER1, shiftRegister);
                    }
                    case PRG_BANK_SELECT -> {
                        isPrgRamDisabled = prgRegisterFields.flagFromField(PrgRegister.PRG_RAM_DISABLE, shiftRegister);
                        int prgBankSelect = prgRegisterFields.fromField(PrgRegister.PRG_BANK_SELECT, shiftRegister);
                        prgMapperMode1.updateRegister(PRG_REGISTER, prgBankSelect);
                        prgMapperMode2.updateRegister(PRG_REGISTER, prgBankSelect);
                        prgMapperMode3.updateRegister(PRG_REGISTER, prgBankSelect);
                    }
                }
                resetShiftRegister();
            }
        }
    }

    private void resetShiftRegister() {
        shiftRegister = 0;
        shiftCount = 0;
    }

    private void writeControlRegister(int value) {
        int chrMode = ctrlFields.fromField(CtrlFields.CHR_MODE, value);
        int prgMode = ctrlFields.fromField(CtrlFields.PRG_MODE, value);
        int nametableMirror = ctrlFields.fromField(CtrlFields.NAMETABLE_MIRROR, value);

        // Notify PPU of new nametable mirroring scheme
        EventType.SET_MIRRORING.notify(createSetMirroringEvent(nametableMirror));

        switch (chrMode) {
            case 0 -> currentChrMapperMode = chrMapperMode1;
            case 1 -> currentChrMapperMode = chrMapperMode2;
        }

        switch (prgMode) {
            case 0, 1 -> currentPrgMapperMode = prgMapperMode1;
            case 2 -> currentPrgMapperMode = prgMapperMode2;
            case 3 -> currentPrgMapperMode = prgMapperMode3;
        }
    }

    private SetMirroringEvent createSetMirroringEvent(int mirrorModeValue) {
        NameTableMirror mirrorMode = switch(mirrorModeValue) {
            case NAMETABLE_MIRROR_1SCREEN_LOWER -> NameTableMirror.SINGLE_LOWER_BANK;
            case NAMETABLE_MIRROR_1SCREEN_UPPER -> NameTableMirror.SINGLE_UPPER_BANK;
            case NAMETABLE_MIRROR_VERTICAL -> NameTableMirror.VERTICAL;
            case NAMETABLE_MIRROR_HORIZONTAL -> NameTableMirror.HORIZONTAL;
            default -> null;    // Can't happen
        };
        return new SetMirroringEvent(mirrorMode);
    }

    private enum CtrlFields {
        @BitFields.BitField(offset=0, size = 2) NAMETABLE_MIRROR,
        @BitFields.BitField(offset=2, size = 2) PRG_MODE,
        @BitFields.BitField(offset=4, size = 1) CHR_MODE
    }

    private enum PrgRegister {
        @BitFields.BitField(offset=0, size = 4) PRG_BANK_SELECT,
        @BitFields.BitField(offset=4, size = 1) PRG_RAM_DISABLE,
    }
}
