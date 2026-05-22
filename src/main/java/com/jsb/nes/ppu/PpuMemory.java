package com.jsb.nes.ppu;

import com.jsb.nes.cartridge.CartridgeHeader;
import com.jsb.nes.common.events.Entity;
import com.jsb.nes.common.events.Event;
import com.jsb.nes.common.events.EventType;
import com.jsb.nes.common.events.messages.LoadCartridgeEvent;

import java.util.function.BiConsumer;
import java.util.function.Function;

import static com.jsb.nes.cartridge.CartridgeHeader.*;
import static com.jsb.nes.cartridge.CartridgeHeader.Flags6.*;

/**
 * The PPU memory.  It breaks down as:
 *    $0000 - $1FFF:  CHR memory, defined by the cartridge mapper, used for pattern tables
 *    $2000 - $2FFF:  Mapped to 2KiB VRAM and mirrored, or remapped by cartridge, used for nametables
 *    $3000 - $3EFF:  Unused
 *    $3F00 - $3FFF:  32 bytes internal palette RAM, mirrored seven times
 */
public class PpuMemory {

    // In reality, VRAM is only 2KiB, and the other two are mirrored in a cartridge-defined
    // manner.  Some cartridges replace or extend the memory up to 4KiB.  It's simpler just
    // to allocate the full amount here and handle it on behalf of the cartridge.
    public static final int VRAM_SIZE = 4096;

    // These are the reader and writer defined by the Mapper for accessing CHR memory.
    private Function<Integer, Integer> chrRead;
    private BiConsumer<Integer, Integer> chrWrite;

    // VRAM.  Defined as int so I don't have to worry about signed bytes
    private int[] vram = new int[VRAM_SIZE];

    // The name table mirroring defined by the cartridge.  Mirroring can also change on the
    // fly.  This capability might be used by the mapper using single-screen mapping to
    // switch nametable banks partway through screen rendering.  I'm not implementing
    // that right now, but probably will later.
    private NameTableMirror definedMirroring;
    private NameTableMirror currentMirroring;

    public PpuMemory() {
        EventType.LOAD_CARTRIDGE.listen(Entity.PPU, this::onCartridgeLoad);
    }

    /**
     * Callback to be invoked when a cartridge is loaded.  It sets the read and write handlers
     * for the cartridge's CHR memory.
     * @param event The {@link Event} that describes the event.  If it's not an instance of
     *              {@link LoadCartridgeEvent}, it will be ignored.
     */
    public void onCartridgeLoad(Event event) {
        if (event instanceof LoadCartridgeEvent loadCartridgeEvent) {
            chrRead = loadCartridgeEvent.chrRead;
            chrWrite = loadCartridgeEvent.chrWrite;

            // Parse header data to get nametable mirroring.  For now, we'll assume that any alternate
            // mirroring means four-way.  If I decide to support any others, I'll add a mechanism
            // for the cartridge to manage the mirroring.
            int flags6 = loadCartridgeEvent.headerData.flags6();
            if (flags6BitFields.flagFromField(ALTERNATIVE_ARRANGEMENT, flags6)) {
                definedMirroring = NameTableMirror.FOUR_WAY;
            } else {
                if (flags6BitFields.fromField(NAMETABLE_ARRANGEMENT, flags6) == 0) {
                    definedMirroring = NameTableMirror.VERTICAL;
                } else {
                    definedMirroring = NameTableMirror.HORIZONTAL;
                }
            }

            currentMirroring = definedMirroring;
        }
    }
}
