package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.BaseCpuTest;
import com.jsb.nes.cpu.ExecutionContext;
import com.jsb.nes.cpu.Interrupt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.jsb.nes.cpu.register.StatusRegister.FLAG_1;
import static com.jsb.nes.cpu.register.StatusRegister.FLAG_B;
import static com.jsb.nes.cpu.register.StatusRegister.FLAG_CARRY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class InterruptCpuTest extends BaseCpuTest {

    @InjectMocks
    private InterruptFsm classUnderTest = new InterruptFsm();

    @Test
    public void testBRK() {
        // Arrange
        context.currentInterrupt = Interrupt.BRK;
        when(registers.getPc()).thenReturn(regPc);
        when(regPc.get()).thenReturn(0x7421);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.get()).thenReturn(FLAG_CARRY | FLAG_1);
        when(memory.read(0xFFFE)).thenReturn((byte) 0x78);
        when(memory.read(0xFFFF)).thenReturn((byte) 0x74);

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(7, cycleCount);
        InOrder checkOrder = inOrder(fsmUtil, regPc);
        checkOrder.verify(regPc).increment();   // Only for BRK
        checkOrder.verify(fsmUtil).pushToStack(any(ExecutionContext.class), eq(0x74));
        checkOrder.verify(fsmUtil).pushToStack(any(ExecutionContext.class), eq(0x21));
        checkOrder.verify(fsmUtil).pushToStack(any(ExecutionContext.class), eq(FLAG_CARRY | FLAG_1 | FLAG_B));

        verify(memory).read(0xFFFE);
        verify(memory).read(0xFFFF);
        verify(regPc).set(0x7478);
        verify(regStatus).setInterruptDisable(true);
    }

    @Test
    public void testIRQ() {
        // Arrange
        context.currentInterrupt = Interrupt.IRQ;
        when(registers.getPc()).thenReturn(regPc);
        when(regPc.get()).thenReturn(0x7431);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.get()).thenReturn(FLAG_CARRY | FLAG_1 | FLAG_B);
        when(memory.read(0xFFFE)).thenReturn((byte) 0x78);
        when(memory.read(0xFFFF)).thenReturn((byte) 0x74);

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(7, cycleCount);
        InOrder checkOrder = inOrder(fsmUtil);
        checkOrder.verify(fsmUtil).pushToStack(any(ExecutionContext.class), eq(0x74));
        checkOrder.verify(fsmUtil).pushToStack(any(ExecutionContext.class), eq(0x31));
        checkOrder.verify(fsmUtil).pushToStack(any(ExecutionContext.class), eq(FLAG_CARRY | FLAG_1));

        verify(memory).read(0xFFFE);
        verify(memory).read(0xFFFF);
        verify(regPc).set(0x7478);
        verify(regStatus).setInterruptDisable(true);
    }

    @Test
    public void testNMI() {
        // Arrange
        context.currentInterrupt = Interrupt.NMI;
        when(registers.getPc()).thenReturn(regPc);
        when(regPc.get()).thenReturn(0x7431);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.get()).thenReturn(FLAG_CARRY | FLAG_1);
        when(memory.read(0xFFFA)).thenReturn((byte) 0x75);
        when(memory.read(0xFFFB)).thenReturn((byte) 0x61);

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(7, cycleCount);
        InOrder checkOrder = inOrder(fsmUtil);
        checkOrder.verify(fsmUtil).pushToStack(any(ExecutionContext.class), eq(0x74));
        checkOrder.verify(fsmUtil).pushToStack(any(ExecutionContext.class), eq(0x31));
        checkOrder.verify(fsmUtil).pushToStack(any(ExecutionContext.class), eq(FLAG_CARRY | FLAG_1));

        verify(memory).read(0xFFFA);
        verify(memory).read(0xFFFB);
        verify(regPc).set(0x6175);
        verify(regStatus).setInterruptDisable(true);
    }

    @Test
    public void testRES() {
        // Test HW Reset interrupt.  We aren't actually emulating this, because it's a lot of work
        // with no real benefit.  But test anyway for completeness.

        // Arrange
        context.currentInterrupt = Interrupt.RES;
        when(registers.getPc()).thenReturn(regPc);
        when(regPc.get()).thenReturn(0x7431);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.get()).thenReturn(FLAG_CARRY | FLAG_1);
        when(memory.read(0xFFFC)).thenReturn((byte) 0x34);
        when(memory.read(0xFFFD)).thenReturn((byte) 0x77);

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(7, cycleCount);
        InOrder checkOrder = inOrder(fsmUtil);
        checkOrder.verify(fsmUtil).pushToStack(any(ExecutionContext.class), eq(0x74));
        checkOrder.verify(fsmUtil).pushToStack(any(ExecutionContext.class), eq(0x31));
        checkOrder.verify(fsmUtil).pushToStack(any(ExecutionContext.class), eq(FLAG_CARRY | FLAG_1));

        verify(memory).read(0xFFFC);
        verify(memory).read(0xFFFD);
        verify(regPc).set(0x7734);
        verify(regStatus).setInterruptDisable(true);
    }
}
