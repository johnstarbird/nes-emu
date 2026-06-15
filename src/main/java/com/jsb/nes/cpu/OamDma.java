package com.jsb.nes.cpu;

import com.jsb.nes.common.ByteUtil;
import com.jsb.nes.common.Clockable;
import com.jsb.nes.common.events.Entity;
import com.jsb.nes.common.events.Event;
import com.jsb.nes.common.events.EventType;
import com.jsb.nes.common.events.messages.OamDmaFinishedEvent;
import com.jsb.nes.common.events.messages.OamDmaStartedEvent;
import com.jsb.nes.ppu.Oam;
import jakarta.inject.Inject;

import static com.jsb.nes.ppu.Oam.OAM_SIZE;

public class OamDma implements Clockable {

    private final CpuMemory cpuMemory;
    private final Oam oam;
    private final ByteUtil byteUtil;

    private int page;       // High byte of memory, already shifted
    private int pointer;    // Pointer within the page
    private int value;      // Value being copied
    private boolean readCycle;  // Alternate read and write cycle
    private boolean idleCycle;  // One or two idle cycles at beginning.  Let's just say one.

    @Inject
    public OamDma(CpuMemory cpuMemory, Oam oam, ByteUtil byteUtil) {
        this.cpuMemory = cpuMemory;
        this.oam = oam;
        this.byteUtil = byteUtil;

        EventType.OAM_DMA_STARTED.listen(Entity.DMA, this::onDmaStarted);
    }

    @Override
    public void onTick() {
        if (idleCycle) {
            idleCycle = false;
            return;
        }

        if (readCycle) {
            value = byteUtil.toUInt(cpuMemory.read(page | pointer));
        } else {
            oam.write(pointer, value);
            if (++pointer == OAM_SIZE) {
                EventType.OAM_DMA_FINISHED.notify(new OamDmaFinishedEvent());
            }
        }
        readCycle = !readCycle;
    }

    public void onDmaStarted(Event event) {
        if (event instanceof OamDmaStartedEvent oamEvent) {
            page = oamEvent.page << 8;
            pointer = 0;
            readCycle = true;
            idleCycle = true;
        }
    }
}
