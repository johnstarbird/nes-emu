package com.jsb.nes.cpu.instructions;

import com.jsb.nes.cpu.BaseCpuTest;
import com.jsb.nes.cpu.Instruction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

/**
 * Test the conditional branch instructions.  This would also be the place to test the
 * unconditional branches (JMP, JSR, RTS, and maybe BRK and RTI), but those are handled
 * entirely by the execution state machine.
 */
@ExtendWith(MockitoExtension.class)
public class BranchInstructionTest extends BaseCpuTest {

    @Test
    public void testBranchOnCarryClearTaken() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isCarry()).thenReturn(false);
        context.branchTaken = false;

        // Act
        Instruction.BCC.action(context);

        // Assert
        assertTrue(context.branchTaken);
    }

    @Test
    public void testBranchOnCarryClearNotTaken() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isCarry()).thenReturn(true);
        context.branchTaken = false;

        // Act
        Instruction.BCC.action(context);

        // Assert
        assertFalse(context.branchTaken);
    }

    @Test
    public void testBranchOnCarrySetTaken() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isCarry()).thenReturn(true);
        context.branchTaken = false;

        // Act
        Instruction.BCS.action(context);

        // Assert
        assertTrue(context.branchTaken);
    }

    @Test
    public void testBranchOnCarrySetNotTaken() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isCarry()).thenReturn(false);
        context.branchTaken = false;

        // Act
        Instruction.BCS.action(context);

        // Assert
        assertFalse(context.branchTaken);
    }

    @Test
    public void testBranchOnEqualTaken() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isZero()).thenReturn(true);
        context.branchTaken = false;

        // Act
        Instruction.BEQ.action(context);

        // Assert
        assertTrue(context.branchTaken);
    }

    @Test
    public void testBranchOnEqualNotTaken() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isZero()).thenReturn(false);
        context.branchTaken = false;

        // Act
        Instruction.BEQ.action(context);

        // Assert
        assertFalse(context.branchTaken);
    }

    @Test
    public void testBranchOnNotEqualTaken() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isZero()).thenReturn(false);
        context.branchTaken = false;

        // Act
        Instruction.BNE.action(context);

        // Assert
        assertTrue(context.branchTaken);
    }

    @Test
    public void testBranchOnNotEqualNotTaken() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isZero()).thenReturn(true);
        context.branchTaken = false;

        // Act
        Instruction.BNE.action(context);

        // Assert
        assertFalse(context.branchTaken);
    }

    @Test
    public void testBranchOnMinusTaken() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isNegative()).thenReturn(true);
        context.branchTaken = false;

        // Act
        Instruction.BMI.action(context);

        // Assert
        assertTrue(context.branchTaken);
    }

    @Test
    public void testBranchOnMinusNotTaken() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isNegative()).thenReturn(false);
        context.branchTaken = false;

        // Act
        Instruction.BMI.action(context);

        // Assert
        assertFalse(context.branchTaken);
    }

    @Test
    public void testBranchOnPlusTaken() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isNegative()).thenReturn(false);
        context.branchTaken = false;

        // Act
        Instruction.BPL.action(context);

        // Assert
        assertTrue(context.branchTaken);
    }

    @Test
    public void testBranchOnPlusNotTaken() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isNegative()).thenReturn(true);
        context.branchTaken = false;

        // Act
        Instruction.BPL.action(context);

        // Assert
        assertFalse(context.branchTaken);
    }

    @Test
    public void testBranchOnOverflowClearTaken() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isOverflow()).thenReturn(false);
        context.branchTaken = false;

        // Act
        Instruction.BVC.action(context);

        // Assert
        assertTrue(context.branchTaken);
    }

    @Test
    public void testBranchOnOverflowClearNotTaken() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isOverflow()).thenReturn(true);
        context.branchTaken = false;

        // Act
        Instruction.BVC.action(context);

        // Assert
        assertFalse(context.branchTaken);
    }

    @Test
    public void testBranchOnOverflowSetTaken() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isOverflow()).thenReturn(true);
        context.branchTaken = false;

        // Act
        Instruction.BVS.action(context);

        // Assert
        assertTrue(context.branchTaken);
    }

    @Test
    public void testBranchOnOverflowSetNotTaken() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isOverflow()).thenReturn(false);
        context.branchTaken = false;

        // Act
        Instruction.BVS.action(context);

        // Assert
        assertFalse(context.branchTaken);
    }

}
