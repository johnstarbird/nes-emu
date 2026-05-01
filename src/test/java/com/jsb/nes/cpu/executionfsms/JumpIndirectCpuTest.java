package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.BaseCpuTest;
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
public class JumpIndirectCpuTest extends BaseCpuTest {

    @InjectMocks
    private JumpIndirectFsm classUnderTest = new JumpIndirectFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x44, 0x13);
        when(memory.read(0x1344)).thenReturn((byte) 0x92);
        when(memory.read(0x1345)).thenReturn((byte) 0x7D);
        when(registers.getPc()).thenReturn(regPc);

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(5, cycleCount);
        verify(regPc).set(0x7D92);
    }

    @Test
    public void testIndirectJumpBug() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0xFF, 0x62);
        when(memory.read(0x62FF)).thenReturn((byte) 0xA4);
        when(memory.read(0x6200)).thenReturn((byte) 0x71);
        when(registers.getPc()).thenReturn(regPc);

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(5, cycleCount);
        verify(regPc).set(0x71A4);

    }
}
