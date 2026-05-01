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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RmwZeroPageXCpuTest extends BaseCpuTest {

    @InjectMocks
    private RmwZeroPageXFsm classUnderTest = new RmwZeroPageXFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x55);
        when(memory.read(0x0075)).thenReturn((byte) 94);
        when(registers.getX()).thenReturn(regX);

        doAnswer(invocation -> {
            int addrLow = invocation.getArgument(1);
            assertSame(regX, invocation.getArgument(2, Register.class));
            context.setEffectiveAddressLow(addrLow + 0x20);
            return null;
        }).when(fsmUtil).setEffectiveAddressLowIndexed(any(ExecutionContext.class), anyInt(), any(Register.class));

        doAnswer(invocation -> {
            assertEquals(94, context.getData());
            context.setData(37);
            return null;
        }).when(action).accept(any(ExecutionContext.class));

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(6, cycleCount);
        InOrder checkOrder = inOrder(memory, action);
        checkOrder.verify(memory).read(0x0075);
        checkOrder.verify(action).accept(any(ExecutionContext.class));
        checkOrder.verify(memory).write(0x0075, (byte) 37);
    }

    @Test
    public void testPageCross() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x95);
        when(memory.read(0x0002)).thenReturn((byte) 45);
        when(registers.getX()).thenReturn(regX);

        doAnswer(invocation -> {
            int addrLow = invocation.getArgument(1);
            assertSame(regX, invocation.getArgument(2, Register.class));
            context.setEffectiveAddressLow((addrLow + 0x6D) & 0xFF);
            context.pageCross = true;
            return null;
        }).when(fsmUtil).setEffectiveAddressLowIndexed(any(ExecutionContext.class), anyInt(), any(Register.class));

        doAnswer(invocation -> {
            assertEquals(45, context.getData());
            context.setData(23);
            return null;
        }).when(action).accept(any(ExecutionContext.class));

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(6, cycleCount);
        assertTrue(context.pageCross);
        InOrder checkOrder = inOrder(memory, action);
        checkOrder.verify(memory).read(0x0002);
        checkOrder.verify(action).accept(any(ExecutionContext.class));
        checkOrder.verify(memory).write(0x0002, (byte) 23);
    }
}
