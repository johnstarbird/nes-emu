package com.jsb.nes.cpu.instructions;

import com.jsb.nes.cpu.BaseCpuTest;
import com.jsb.nes.cpu.Instruction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Test:
 *  - Logical instructions:  AND, BIT, EOR, ORA
 *  - Bit shifts: ASL, LSR, ROL, ROR
 *  TODO: Implement ASL tests.  I missed that the first time around
 */
@ExtendWith(MockitoExtension.class)
public class LogicalInstructionTest extends BaseCpuTest {
    @Test
    public void testAndPositive() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(0b1001_0111);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b0011_0101);

        // Act
        Instruction.AND.action(context);

        // Assert
        verify(regA).set(0b0001_0101);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testAndNegative() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(0b1011_1001);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b1010_0101);

        // Act
        Instruction.AND.action(context);

        // Assert
        verify(regA).set(0b1010_0001);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testAndZero() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(0b1010_0101);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b0101_1000);

        // Act
        Instruction.AND.action(context);

        // Assert
        verify(regA).set(0b0000_0000);
        verify(regStatus).setZero(true);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testBitOnes() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(0b1101_0111);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b1111_0101);

        // Act
        Instruction.BIT.action(context);

        // Assert
        verify(regA, never()).set(anyInt());
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(true);
        verify(regStatus).setOverflow(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testBitZeros() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(0b1011_1001);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b0110_0101);

        // Act
        Instruction.BIT.action(context);

        // Assert
        verify(regA, never()).set(anyInt());
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verify(regStatus).setOverflow(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testBitAllZero() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(0b1010_0101);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b0101_1000);

        // Act
        Instruction.BIT.action(context);

        // Assert
        verify(regA, never()).set(anyInt());
        verify(regStatus).setZero(true);
        verify(regStatus).setNegative(false);
        verify(regStatus).setOverflow(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testEorPositive() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(0b1001_0111);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b1011_0101);

        // Act
        Instruction.EOR.action(context);

        // Assert
        verify(regA).set(0b0010_0010);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testEorNegative() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(0b0011_1001);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b1010_0101);

        // Act
        Instruction.EOR.action(context);

        // Assert
        verify(regA).set(0b1001_1100);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testEorZero() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(0b1010_0101);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b1010_0101);

        // Act
        Instruction.EOR.action(context);

        // Assert
        verify(regA).set(0b0000_0000);
        verify(regStatus).setZero(true);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testOraPositive() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(0b0001_0111);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b0011_0101);

        // Act
        Instruction.ORA.action(context);

        // Assert
        verify(regA).set(0b0011_0111);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testOraNegative() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(0b1011_1001);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b1010_0101);

        // Act
        Instruction.ORA.action(context);

        // Assert
        verify(regA).set(0b1011_1101);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testOraZero() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(0b0000_0000);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b0000_0000);

        // Act
        Instruction.ORA.action(context);

        // Assert
        verify(regA).set(0b0000_0000);
        verify(regStatus).setZero(true);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testAslWithCarryZero() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b0010_0110);

        // Act
        Instruction.ASL.action(context);

        // Assert
        assertEquals(0b0100_1100, context.getData());
        verify(regStatus).setCarry(false);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testAslWithCarryOne() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b1010_0111);

        // Act
        Instruction.ASL.action(context);

        // Assert
        assertEquals(0b0100_1110, context.getData());
        verify(regStatus).setCarry(true);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testAslNegative() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b0100_0101);

        // Act
        Instruction.ASL.action(context);

        // Assert
        assertEquals(0b1000_1010, context.getData());
        verify(regStatus).setCarry(false);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testAslZero() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b1000_0000);

        // Act
        Instruction.ASL.action(context);

        // Assert
        assertEquals(0b0000_0000, context.getData());
        verify(regStatus).setCarry(true);
        verify(regStatus).setZero(true);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testLsrWithCarryZero() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b1010_0110);

        // Act
        Instruction.LSR.action(context);

        // Assert
        assertEquals(0b0101_0011, context.getData());
        verify(regStatus).setCarry(false);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testLsrWithCarryOne() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b1010_0111);

        // Act
        Instruction.LSR.action(context);

        // Assert
        assertEquals(0b0101_0011, context.getData());
        verify(regStatus).setCarry(true);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testLsrZero() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b0000_0001);

        // Act
        Instruction.LSR.action(context);

        // Assert
        assertEquals(0b0000_0000, context.getData());
        verify(regStatus).setCarry(true);
        verify(regStatus).setZero(true);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testRolWithCarryZeroToOne() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.getCarry()).thenReturn(0);
        context.setData(0b1010_0110);

        // Act
        Instruction.ROL.action(context);

        // Assert
        assertEquals(0b0100_1100, context.getData());
        verify(regStatus).setCarry(true);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testRolWithCarryOneToZero() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.getCarry()).thenReturn(1);
        context.setData(0b0001_0110);

        // Act
        Instruction.ROL.action(context);

        // Assert
        assertEquals(0b0010_1101, context.getData());
        verify(regStatus).setCarry(false);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testRolNegative() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.getCarry()).thenReturn(1);
        context.setData(0b0101_0110);

        // Act
        Instruction.ROL.action(context);

        // Assert
        assertEquals(0b1010_1101, context.getData());
        verify(regStatus).setCarry(false);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testRolZero() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.getCarry()).thenReturn(0);
        context.setData(0b1000_0000);

        // Act
        Instruction.ROL.action(context);

        // Assert
        assertEquals(0b0000_0000, context.getData());
        verify(regStatus).setCarry(true);
        verify(regStatus).setZero(true);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    // TODO:  Need to implement these when I get back
    @Test
    public void testRorWithCarryZeroToOne() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isCarry()).thenReturn(false);
        context.setData(0b1010_0101);

        // Act
        Instruction.ROR.action(context);

        // Assert
        assertEquals(0b0101_0010, context.getData());
        verify(regStatus).setCarry(true);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testRorWithCarryOneToZero() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isCarry()).thenReturn(true);
        context.setData(0b0011_0110);

        // Act
        Instruction.ROR.action(context);

        // Assert
        assertEquals(0b1001_1011, context.getData());
        verify(regStatus).setCarry(false);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testRorZero() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.isCarry()).thenReturn(false);
        context.setData(0b0000_0001);

        // Act
        Instruction.ROR.action(context);

        // Assert
        assertEquals(0b0000_0000, context.getData());
        verify(regStatus).setCarry(true);
        verify(regStatus).setZero(true);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

}
