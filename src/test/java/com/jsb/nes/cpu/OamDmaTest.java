package com.jsb.nes.cpu;

import com.jsb.nes.common.ByteUtil;
import com.jsb.nes.common.events.Entity;
import com.jsb.nes.common.events.EventType;
import com.jsb.nes.common.events.messages.OamDmaStartedEvent;
import com.jsb.nes.ppu.Oam;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyByte;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OamDmaTest {

    @Mock
    private Oam oam;
    @Mock
    private CpuMemory cpuMemory;
    @Mock
    private ByteUtil byteUtil;

    @InjectMocks
    private OamDma classUnderTest;

    @Test
    public void testOamDma() {
        // Arrange
        when(byteUtil.toUInt(anyByte())).thenAnswer(invocation -> invocation.getArgument(0, Byte.class) & 0xFF);
        for (int i = 0; i < 256; i++) {
            when(cpuMemory.read(0x300 + i)).thenReturn((byte)i);
        }
        final boolean[] stillRunning = new boolean[]{true};
        EventType.OAM_DMA_FINISHED.listen(Entity.SYSTEM, event -> stillRunning[0] = false);
        OamDmaStartedEvent startEvent = new OamDmaStartedEvent();
        startEvent.page = 0x03;
        int cycleCount = 0;

        // Act
        EventType.OAM_DMA_STARTED.notify(startEvent);
        while (stillRunning[0] && cycleCount < 550) {   // To prevent runaways
            classUnderTest.onTick();
            cycleCount++;
        }

        // Assert
        assertEquals(513, cycleCount);
        for (int i = 0; i < 256; i++) {
            verify(oam).write(i, i);
        }
    }
}
