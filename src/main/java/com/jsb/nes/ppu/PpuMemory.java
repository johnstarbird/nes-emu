package com.jsb.nes.ppu;

import com.jsb.nes.common.events.Entity;
import com.jsb.nes.common.events.EventType;
import com.jsb.nes.common.events.messages.LoadCartridgeEvent;
import com.jsb.nes.common.events.messages.SetMirroringEvent;
import jakarta.inject.Singleton;

import java.util.function.BiConsumer;
import java.util.function.Function;

import static com.jsb.nes.cartridge.CartridgeHeader.Flags6.ALTERNATIVE_ARRANGEMENT;
import static com.jsb.nes.cartridge.CartridgeHeader.Flags6.NAMETABLE_ARRANGEMENT;
import static com.jsb.nes.cartridge.CartridgeHeader.flags6BitFields;
import static com.jsb.nes.common.ByteUtil.BYTE_MASK;

/**
 * The PPU memory.  It breaks down as:
 *    $0000 - $1FFF:  CHR memory, defined by the cartridge mapper, used for pattern tables
 *    $2000 - $2FFF:  Mapped to 2KiB VRAM and mirrored, or remapped by cartridge, used for nametables
 *    $3000 - $3EFF:  VRAM mirror, or at least most of it.
 *    $3F00 - $3FFF:  32 bytes internal palette RAM, mirrored seven times
 */
@Singleton
public class PpuMemory {

    public static final int CHR_MEMORY_START = 0x0000;
    public static final int CHR_MEMORY_END = 0x1FFF;

    public static final int VRAM_MEMORY_START = 0x2000;
    public static final int VRAM_MEMORY_END = 0x2FFF;
    public static final int VRAM_MIRROR_START = 0x3000;
    public static final int VRAM_MIRROR_END = 0x3EFF;
    public static final int VRAM_MIRROR_OFFSET = VRAM_MIRROR_START - VRAM_MEMORY_START;

    public static final int PALETTE_MEMORY_START = 0x3F00;
    public static final int PALETTE_MEMORY_END = 0x3FFF;
    public static final int BACKGROUND_PALETTE_START = 0x3F00;
    public static final int SPRITE_PALETTE_START = 0x3F10;
    public static final int PALETTE_SIZE = 32;
    public static final int PALETTE_ADDRESS_MASK = 0b0001_1111;   // Low 5 bits = 0 - 31
    public static final int PALETTE_SLOT_SELECT = 0b0000_0011;   // Slot within palette
    public static final int PALETTE_SPRITE_TO_BG_MASK = 0b0000_1111;    // Mask off the BG/Sprite selector

    // In reality, VRAM is only 2KiB. That's enough for two of the four nametables; the other
    // two are mirrored in a cartridge-defined manner.  Some cartridges replace or extend the
    // memory up to 4KiB.  It's simpler just to allocate the full amount here and handle it on
    // behalf of the cartridge if necessary.
    public static final int VRAM_SIZE = 4096;

    // These are the reader and writer defined by the Mapper for accessing CHR memory.
    private Function<Integer, Integer> chrRead;
    private BiConsumer<Integer, Integer> chrWrite;

    // VRAM.  Defined as int so I don't have to worry about signed bytes
    private final int[] vram = new int[VRAM_SIZE];

    // Palette RAM
    private final int[] palette = new int[PALETTE_SIZE];

    private NameTableMirror mirrorMode;

    public PpuMemory() {
        EventType.LOAD_CARTRIDGE.listen(Entity.PPU, this::onCartridgeLoad);
        EventType.SET_MIRRORING.listen(Entity.PPU, this::onSetMirroring);
    }

    public int read(int address) {
        if (address >= CHR_MEMORY_START && address <= CHR_MEMORY_END) {
            return chrRead.apply(address);
        } else if (address >= VRAM_MEMORY_START && address <= VRAM_MIRROR_END) {
            if (address >= VRAM_MIRROR_START) {
                address -= VRAM_MIRROR_OFFSET;
            }
            return vram[mirrorMode.translate(address)];
        } else if (address >= PALETTE_MEMORY_START && address <= PALETTE_MEMORY_END) {
            // Mask off the base address and any mirroring to get the array index
            int paletteAddress = address & PALETTE_ADDRESS_MASK;

            // If the address is for slot 0 of any sprite palette, convert it to the
            // corresponding background slot, since they share the value.
            if ((paletteAddress & PALETTE_SLOT_SELECT) == 0) {
                paletteAddress &= PALETTE_SPRITE_TO_BG_MASK;
            }
            return palette[paletteAddress];
        }

        return 0;
    }

    public void write(int address, int value) {
        if (address >= CHR_MEMORY_START && address <= CHR_MEMORY_END) {
            chrWrite.accept(address, value & BYTE_MASK);
        } else if (address >= VRAM_MEMORY_START && address <= VRAM_MIRROR_END) {
            if (address >= VRAM_MIRROR_START) {
                address -= VRAM_MIRROR_OFFSET;
            }
            vram[mirrorMode.translate(address)] = value & BYTE_MASK;
        } else if (address >= PALETTE_MEMORY_START && address <= PALETTE_MEMORY_END) {
            // Mask off the base address and any mirroring to get the array index
            int paletteAddress = address & PALETTE_ADDRESS_MASK;

            // If the address is for slot 0 of any sprite palette, convert it to the
            // corresponding background slot, since they share the value.
            if ((paletteAddress & PALETTE_SLOT_SELECT) == 0) {
                paletteAddress &= PALETTE_SPRITE_TO_BG_MASK;
            }
            palette[paletteAddress] = value & BYTE_MASK;
        }
    }

    /**
     * Callback to be invoked when a cartridge is loaded.  It sets the read and write handlers
     * for the cartridge's CHR memory.
     * @param event The {@link com.jsb.nes.common.events.Event} that describes the event.  If it's not an instance of
     *              {@link LoadCartridgeEvent}, it will be ignored.
     */
    public void onCartridgeLoad(com.jsb.nes.common.events.Event event) {
        if (event instanceof LoadCartridgeEvent loadCartridgeEvent) {
            chrRead = loadCartridgeEvent.chrRead;
            chrWrite = loadCartridgeEvent.chrWrite;

            // Parse header data to get nametable mirroring.  For now, we'll assume that any alternate
            // mirroring means four-way.  If I decide to support any others, I'll add a mechanism
            // for the cartridge to manage the mirroring.
            int flags6 = loadCartridgeEvent.headerData.flags6();
            // The name table mirroring defined by the cartridge.  Mirroring can also change on the
            // fly.  This capability might be used by the mapper using single-screen mapping to
            // switch nametable banks partway through screen rendering.  I'm not implementing
            // that right now, but probably will later.
            if (flags6BitFields.flagFromField(ALTERNATIVE_ARRANGEMENT, flags6)) {
                mirrorMode = NameTableMirror.FOUR_WAY;
            } else {
                if (flags6BitFields.fromField(NAMETABLE_ARRANGEMENT, flags6) == 0) {
                    mirrorMode = NameTableMirror.HORIZONTAL;  // For vertical-scrolling games
                } else {
                    mirrorMode = NameTableMirror.VERTICAL;    // For horizontal-scrolling games
                }
            }
        }
    }

    /**
     * The cartridge mapper has changed the current type of VRAM mirroring to be used
     * @param event The {@link com.jsb.nes.common.events.Event} that describes the event.  If it's not an instance of
     *              {@link SetMirroringEvent}, it will be ignored.
     */
    public void onSetMirroring(com.jsb.nes.common.events.Event event) {
        if (event instanceof SetMirroringEvent setMirroringEvent) {
            mirrorMode = setMirroringEvent.mirroring;
        }
    }
}
