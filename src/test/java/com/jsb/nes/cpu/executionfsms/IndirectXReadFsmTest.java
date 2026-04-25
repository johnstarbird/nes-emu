package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class IndirectXReadFsmTest extends BaseFsmTest {

    @InjectMocks
    private IndirectXReadFsm classUnderTest = new IndirectXReadFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x30);
        when(registers.getX()).thenReturn(regX);
        when(regX.get()).thenReturn(0x11);
        when(memory.read(0x0041)).thenReturn((byte) 0x88);
        when(memory.read(0x0042)).thenReturn((byte) 0x62);
        when(memory.read(0x6288)).thenReturn((byte) 0xDD);

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(6, cycleCount);
        verify(regX).get();
        verify(memory).read(0x41);
        verify(memory).read(0x42);
        verify(memory).read(0x6288);
        verify(action).accept(any(ExecutionContext.class));
        assertEquals(0xDD, context.getData());
    }
}
