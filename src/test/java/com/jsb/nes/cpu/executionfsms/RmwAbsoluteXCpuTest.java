package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.BaseCpuTest;
import com.jsb.nes.cpu.ExecutionContext;
import com.jsb.nes.cpu.register.Register;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RmwAbsoluteXCpuTest extends BaseCpuTest {

    @InjectMocks
    private RmwAbsoluteXFsm classUnderTest = new RmwAbsoluteXFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x9A, 0x03);
        when(memory.read(0x03BC)).thenReturn((byte) 64);
        when(registers.getX()).thenReturn(regX);

        doAnswer(invocation -> {
            int addrLow = invocation.getArgument(1);
            assertSame(regX, invocation.getArgument(2, Register.class));
            context.setEffectiveAddressLow(addrLow + 0x22);
            return null;
        }).when(fsmUtil).setEffectiveAddressLowIndexed(any(ExecutionContext.class), anyInt(), any(Register.class));
        doAnswer(invocation -> {
            context.setEffectiveAddressHigh(invocation.getArgument(1));
            return null;
        }).when(fsmUtil).setEffectiveAddressHigh(any(ExecutionContext.class), anyInt());

        doAnswer(invocation -> {
            assertEquals(64, context.getData());
            context.setData(35);
            return null;
        }).when(action).accept(any(ExecutionContext.class));

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(7, cycleCount);
        InOrder checkOrder = inOrder(memory, action);
        checkOrder.verify(memory).read(0x03BC);
        checkOrder.verify(action).accept(any(ExecutionContext.class));
        checkOrder.verify(memory).write(0x03BC, (byte) 35);
    }

    @Test
    public void testPageCross() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x77, 0x03);
        when(memory.read(0x0401)).thenReturn((byte) 45);
        when(registers.getX()).thenReturn(regX);

        doAnswer(invocation -> {
            int addrLow = invocation.getArgument(1);
            assertSame(regX, invocation.getArgument(2, Register.class));
            context.setEffectiveAddressLow((addrLow + 0x8A) & 0xFF);
            context.pageCross = true;
            return null;
        }).when(fsmUtil).setEffectiveAddressLowIndexed(any(ExecutionContext.class), anyInt(), any(Register.class));
        doAnswer(invocation -> {
            int addrHigh = invocation.getArgument(1);
            context.setEffectiveAddressHigh(addrHigh + 1);
            return null;
        }).when(fsmUtil).setEffectiveAddressHigh(any(ExecutionContext.class), anyInt());

        doAnswer(invocation -> {
            assertEquals(45, context.getData());
            context.setData(111);
            return null;
        }).when(action).accept(any(ExecutionContext.class));

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(7, cycleCount);
        assertTrue(context.pageCross);
        InOrder checkOrder = inOrder(memory, action);
        checkOrder.verify(memory).read(0x0401);
        checkOrder.verify(action).accept(any(ExecutionContext.class));
        checkOrder.verify(memory).write(0x0401, (byte) 111);
    }
}
