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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class IndirectYStoreCpuTest extends BaseCpuTest {

    @InjectMocks
    private IndirectYStoreFsm classUnderTest = new IndirectYStoreFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x30);
        when(memory.read(0x30)).thenReturn((byte) 0x55);
        when(memory.read(0x31)).thenReturn((byte) 0x66);
        when(registers.getY()).thenReturn(regY);

        doAnswer(invocation -> {
            int addrLow = invocation.getArgument(1);
            assertSame(regY, invocation.getArgument(2, Register.class));
            context.setEffectiveAddressLow(addrLow + 0x34);
            return null;
        }).when(fsmUtil).setEffectiveAddressLowIndexed(any(ExecutionContext.class), anyInt(), any(Register.class));
        doAnswer(invocation -> {
            context.setEffectiveAddressHigh(invocation.getArgument(1));
            return null;
        }).when(fsmUtil).setEffectiveAddressHigh(any(ExecutionContext.class), anyInt());

        doAnswer(invocation -> {
            context.setData(99);
            return null;
        }).when(action).accept(any(ExecutionContext.class));

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(6, cycleCount);
        verify(memory).write(0x6689, (byte) 99);
        verify(action).accept(any(ExecutionContext.class));
        assertEquals(99, context.getData());
    }

    @Test
    public void testOverflowZeroPage() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0xFF);
        when(memory.read(0xFF)).thenReturn((byte) 0x55);
        when(memory.read(0x00)).thenReturn((byte) 0x66);
        when(registers.getY()).thenReturn(regY);

        doAnswer(invocation -> {
            int addrLow = invocation.getArgument(1);
            assertSame(regY, invocation.getArgument(2, Register.class));
            context.setEffectiveAddressLow(addrLow + 0x34);
            return null;
        }).when(fsmUtil).setEffectiveAddressLowIndexed(any(ExecutionContext.class), anyInt(), any(Register.class));
        doAnswer(invocation -> {
            context.setEffectiveAddressHigh(invocation.getArgument(1));
            return null;
        }).when(fsmUtil).setEffectiveAddressHigh(any(ExecutionContext.class), anyInt());

        doAnswer(invocation -> {
            context.setData(32);
            return null;
        }).when(action).accept(any(ExecutionContext.class));

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(6, cycleCount);
        verify(memory).write(0x6689, (byte) 32);
        verify(action).accept(any(ExecutionContext.class));
        assertEquals(32, context.getData());
    }

    @Test
    public void testCrossPage() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x30);
        when(memory.read(0x30)).thenReturn((byte) 0x55);
        when(memory.read(0x31)).thenReturn((byte) 0x66);
        when(registers.getY()).thenReturn(regY);

        doAnswer(invocation -> {
            int addrLow = invocation.getArgument(1);
            assertSame(regY, invocation.getArgument(2, Register.class));
            context.setEffectiveAddressLow(addrLow + 0xBB);
            context.pageCross = true;
            return null;
        }).when(fsmUtil).setEffectiveAddressLowIndexed(any(ExecutionContext.class), anyInt(), any(Register.class));
        doAnswer(invocation -> {
            int addressHigh = invocation.getArgument(1);
            context.setEffectiveAddressHigh(addressHigh + 1);
            return null;
        }).when(fsmUtil).setEffectiveAddressHigh(any(ExecutionContext.class), anyInt());

        doAnswer(invocation -> {
            context.setData(79);
            return null;
        }).when(action).accept(any(ExecutionContext.class));

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(6, cycleCount);
        verify(memory).write(0x6710, (byte) 79);
        assertTrue(context.pageCross);
        verify(action).accept(any(ExecutionContext.class));
        assertEquals(79, context.getData());
    }
}
