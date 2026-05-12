package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.BaseCpuTest;
import com.jsb.nes.cpu.ExecutionContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BranchCpuTest extends BaseCpuTest {

    @InjectMocks
    private BranchFsm classUnderTest = new BranchFsm();

    @Test
    public void testBranchNotTaken() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x40);
        when(registers.getPc()).thenReturn(regPc);
        when(regPc.get()).thenReturn(0x5225);
        doAnswer(invocation -> {
            context.branchTaken = false;
            return null;
        }).when(action).accept(any(ExecutionContext.class));

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(2, cycleCount);
        assertEquals(0x40, context.branchOffset);
        verify(regPc, never()).set(anyInt());
    }

    @Test
    public void testBranchTakenNoPageCross() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x40);
        when(registers.getPc()).thenReturn(regPc);
        when(regPc.get()).thenReturn(0x5225);
        doAnswer(invocation -> {
            context.branchTaken = true;
            return null;
        }).when(action).accept(any(ExecutionContext.class));

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(3, cycleCount);
        assertEquals(0x40, context.branchOffset);
        verify(regPc).set(0x5265);
    }

    @Test
    public void testBranchTakenBackwardNoPageCross() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0xC0); // -0x40 byte
        when(registers.getPc()).thenReturn(regPc);
        when(regPc.get()).thenReturn(0x5275);
        doAnswer(invocation -> {
            context.branchTaken = true;
            return null;
        }).when(action).accept(any(ExecutionContext.class));

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(3, cycleCount);
        assertEquals(-0x40, context.branchOffset);
        verify(regPc).set(0x5235);
    }

    @Test
    public void testBranchTakenPageCross() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x40);
        when(registers.getPc()).thenReturn(regPc);
        when(regPc.get()).thenReturn(0x52D5);
        doAnswer(invocation -> {
            context.branchTaken = true;
            return null;
        }).when(action).accept(any(ExecutionContext.class));

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(4, cycleCount);
        assertEquals(0x40, context.branchOffset);
        verify(regPc).set(0x5315);
    }

    @Test
    public void testBranchTakenBackwardPageCross() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0xC0); // -0x40 byte
        when(registers.getPc()).thenReturn(regPc);
        when(regPc.get()).thenReturn(0x5225);
        doAnswer(invocation -> {
            context.branchTaken = true;
            return null;
        }).when(action).accept(any(ExecutionContext.class));

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(4, cycleCount);
        assertEquals(-0x40, context.branchOffset);
        verify(regPc).set(0x51E5);
    }
}
