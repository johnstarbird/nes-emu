package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.BaseCpuTest;
import com.jsb.nes.cpu.ExecutionContext;
import com.jsb.nes.cpu.register.Register;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AbsoluteXReadCpuTest extends BaseCpuTest {

    @InjectMocks
    private AbsoluteXReadFsm classUnderTest = new AbsoluteXReadFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x22, 0x03);
        when(memory.read(0x0352)).thenReturn((byte)25);
        when(registers.getX()).thenReturn(regX);

        doAnswer(invocation -> {
            int addrLow = invocation.getArgument(1);
            assertSame(regX, invocation.getArgument(2, Register.class));
            context.setEffectiveAddressLow(addrLow + 0x30);
            return null;
        }).when(fsmUtil).setEffectiveAddressLowIndexed(any(ExecutionContext.class), anyInt(), any(Register.class));
        doAnswer(invocation -> {
            context.setEffectiveAddressHigh(invocation.getArgument(1));
            return null;
        }).when(fsmUtil).setEffectiveAddressHigh(any(ExecutionContext.class), anyInt());

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(4, cycleCount);
        verify(memory).read(0x0352);
        verify(action).accept(any(ExecutionContext.class));
        assertEquals(25, context.getData());
    }

    @Test
    public void testPageCross() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x22, 0x03);
        when(memory.read(0x0412)).thenReturn((byte)25);
        when(registers.getX()).thenReturn(regX);

        doAnswer(invocation -> {
            int addrLow = invocation.getArgument(1);
            assertSame(regX, invocation.getArgument(2, Register.class));
            context.setEffectiveAddressLow((addrLow + 0xF0) & 0xFF);
            context.pageCross = true;
            return null;
        }).when(fsmUtil).setEffectiveAddressLowIndexed(any(ExecutionContext.class), anyInt(), any(Register.class));
        doAnswer(invocation -> {
            int addrHigh = invocation.getArgument(1);
            context.setEffectiveAddressHigh(addrHigh + 1);
            return null;
        }).when(fsmUtil).setEffectiveAddressHigh(any(ExecutionContext.class), anyInt());

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(5, cycleCount);
        verify(memory).read(0x0412);
        verify(action).accept(any(ExecutionContext.class));
        assertEquals(25, context.getData());
    }
}
