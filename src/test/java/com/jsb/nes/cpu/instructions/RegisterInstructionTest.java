package com.jsb.nes.cpu.instructions;

import com.jsb.nes.cpu.BaseCpuTest;
import com.jsb.nes.cpu.Instruction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Test instructions that move registers around:
 *  - Load/Store:  LDA, LDX, LDY, STA, STX, STY
 *  - Transfer: TAX, TAY, TSX, TXA, TXS, TYA
 *  - Stack operations: PHA, PHP, PLA, PLP
 */
@ExtendWith(MockitoExtension.class)
public class RegisterInstructionTest extends BaseCpuTest {

    @Test
    public void testLoadAccumulator() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(58);

        // Act
        Instruction.LDA.action(context);

        // Assert
        verify(regA).set(58);
        verify(regStatus).setNegative(false);
        verify(regStatus).setZero(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testLoadAccumulatorNegative() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(160);

        // Act
        Instruction.LDA.action(context);

        // Assert
        verify(regA).set(160);
        verify(regStatus).setNegative(true);
        verify(regStatus).setZero(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testLoadAccumulatorZero() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0);

        // Act
        Instruction.LDA.action(context);

        // Assert
        verify(regA).set(0);
        verify(regStatus).setNegative(false);
        verify(regStatus).setZero(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testLoadXRegister() {
        // Arrange
        when(registers.getX()).thenReturn(regX);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(58);

        // Act
        Instruction.LDX.action(context);

        // Assert
        verify(regX).set(58);
        verify(regStatus).setNegative(false);
        verify(regStatus).setZero(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testLoadXRegisterNegative() {
        // Arrange
        when(registers.getX()).thenReturn(regX);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(160);

        // Act
        Instruction.LDX.action(context);

        // Assert
        verify(regX).set(160);
        verify(regStatus).setNegative(true);
        verify(regStatus).setZero(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testLoadXRegisterZero() {
        // Arrange
        when(registers.getX()).thenReturn(regX);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0);

        // Act
        Instruction.LDX.action(context);

        // Assert
        verify(regX).set(0);
        verify(regStatus).setNegative(false);
        verify(regStatus).setZero(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testLoadYRegister() {
        // Arrange
        when(registers.getY()).thenReturn(regY);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(58);

        // Act
        Instruction.LDY.action(context);

        // Assert
        verify(regY).set(58);
        verify(regStatus).setNegative(false);
        verify(regStatus).setZero(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testLoadYRegisterNegative() {
        // Arrange
        when(registers.getY()).thenReturn(regY);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(160);

        // Act
        Instruction.LDY.action(context);

        // Assert
        verify(regY).set(160);
        verify(regStatus).setNegative(true);
        verify(regStatus).setZero(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testLoadYRegisterZero() {
        // Arrange
        when(registers.getY()).thenReturn(regY);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0);

        // Act
        Instruction.LDY.action(context);

        // Assert
        verify(regY).set(0);
        verify(regStatus).setNegative(false);
        verify(regStatus).setZero(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testStoreAccumulator() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(45);

        // Act
        Instruction.STA.action(context);

        // Assert
        assertEquals(45, context.getData());
        verifyNoInteractions(regStatus);
    }

    @Test
    public void testStoreXRegister() {
        // Arrange
        when(registers.getX()).thenReturn(regX);
        when(regX.get()).thenReturn(54);

        // Act
        Instruction.STX.action(context);

        // Assert
        assertEquals(54, context.getData());
        verifyNoInteractions(regStatus);
    }

    @Test
    public void testStoreYRegister() {
        // Arrange
        when(registers.getY()).thenReturn(regY);
        when(regY.get()).thenReturn(63);

        // Act
        Instruction.STY.action(context);

        // Assert
        assertEquals(63, context.getData());
        verifyNoInteractions(regStatus);
    }

    @Test
    public void testTransferAccumulatorToXRegister() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(99);
        when(registers.getX()).thenReturn(regX);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.TAX.action(context);

        // Assert
        verify(regX).set(99);
        verify(regStatus).setNegative(false);
        verify(regStatus).setZero(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testTransferAccumulatorToXRegisterNegative() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(210);
        when(registers.getX()).thenReturn(regX);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.TAX.action(context);

        // Assert
        verify(regX).set(210);
        verify(regStatus).setNegative(true);
        verify(regStatus).setZero(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testTransferAccumulatorToXRegisterZero() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(0);
        when(registers.getX()).thenReturn(regX);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.TAX.action(context);

        // Assert
        verify(regX).set(0);
        verify(regStatus).setNegative(false);
        verify(regStatus).setZero(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testTransferAccumulatorToYRegister() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(99);
        when(registers.getY()).thenReturn(regY);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.TAY.action(context);

        // Assert
        verify(regY).set(99);
        verify(regStatus).setNegative(false);
        verify(regStatus).setZero(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testTransferAccumulatorToYRegisterNegative() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(210);
        when(registers.getY()).thenReturn(regY);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.TAY.action(context);

        // Assert
        verify(regY).set(210);
        verify(regStatus).setNegative(true);
        verify(regStatus).setZero(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testTransferAccumulatorToYRegisterZero() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(0);
        when(registers.getY()).thenReturn(regY);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.TAY.action(context);

        // Assert
        verify(regY).set(0);
        verify(regStatus).setNegative(false);
        verify(regStatus).setZero(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testTransferStackPointerToXRegister() {
        // Arrange
        when(registers.getSp()).thenReturn(regSp);
        when(regSp.get()).thenReturn(120);
        when(registers.getX()).thenReturn(regX);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.TSX.action(context);

        // Assert
        verify(regX).set(120);
        verify(regStatus).setNegative(false);
        verify(regStatus).setZero(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testTransferStackPointerToXRegisterNegative() {
        // Arrange
        when(registers.getSp()).thenReturn(regSp);
        when(regSp.get()).thenReturn(255);
        when(registers.getX()).thenReturn(regX);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.TSX.action(context);

        // Assert
        verify(regX).set(255);
        verify(regStatus).setNegative(true);
        verify(regStatus).setZero(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testTransferStackPointerToXRegisterZero() {
        // Arrange
        when(registers.getSp()).thenReturn(regSp);
        when(regSp.get()).thenReturn(0);
        when(registers.getX()).thenReturn(regX);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.TSX.action(context);

        // Assert
        verify(regX).set(0);
        verify(regStatus).setNegative(false);
        verify(regStatus).setZero(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testTransferXRegisterToAccumulator() {
        // Arrange
        when(registers.getX()).thenReturn(regX);
        when(regX.get()).thenReturn(25);
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.TXA.action(context);

        // Assert
        verify(regA).set(25);
        verify(regStatus).setNegative(false);
        verify(regStatus).setZero(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testTransferXRegisterToAccumulatorNegative() {
        // Arrange
        when(registers.getX()).thenReturn(regX);
        when(regX.get()).thenReturn(144);
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.TXA.action(context);

        // Assert
        verify(regA).set(144);
        verify(regStatus).setNegative(true);
        verify(regStatus).setZero(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testTransferXRegisterToAccumulatorZero() {
        // Arrange
        when(registers.getX()).thenReturn(regX);
        when(regX.get()).thenReturn(0);
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.TXA.action(context);

        // Assert
        verify(regA).set(0);
        verify(regStatus).setNegative(false);
        verify(regStatus).setZero(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testTransferXRegisterToStackPointer() {
        // Arrange
        when(registers.getX()).thenReturn(regX);
        when(regX.get()).thenReturn(245);
        when(registers.getSp()).thenReturn(regSp);

        // Act
        Instruction.TXS.action(context);

        // Assert
        verify(regSp).set(245);
        verifyNoInteractions(regStatus);    // This is the only transfer that doesn't set flags

    }

    @Test
    public void testTransferYRegisterToAccumulator() {
        // Arrange
        when(registers.getY()).thenReturn(regY);
        when(regY.get()).thenReturn(25);
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.TYA.action(context);

        // Assert
        verify(regA).set(25);
        verify(regStatus).setNegative(false);
        verify(regStatus).setZero(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testTransferYRegisterToAccumulatorNegative() {
        // Arrange
        when(registers.getY()).thenReturn(regY);
        when(regY.get()).thenReturn(144);
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.TYA.action(context);

        // Assert
        verify(regA).set(144);
        verify(regStatus).setNegative(true);
        verify(regStatus).setZero(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testTransferYRegisterToAccumulatorZero() {
        // Arrange
        when(registers.getY()).thenReturn(regY);
        when(regY.get()).thenReturn(0);
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.TYA.action(context);

        // Assert
        verify(regA).set(0);
        verify(regStatus).setNegative(false);
        verify(regStatus).setZero(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testPushAccumulator() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(regA.get()).thenReturn(68);

        // Act
        Instruction.PHA.action(context);

        // Assert
        assertEquals(68, context.getData());
        verifyNoInteractions(regStatus);
    }

    @Test
    public void testPushStatusRegister() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        when(regStatus.get()).thenReturn(0b1000_0010);

        // Act
        Instruction.PHP.action(context);

        // Assert
        assertEquals(0b1011_0010, context.getData());   // Includes 1 and B registers
        verify(regStatus).get();
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testPullAccumulator() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(86);

        // Act
        Instruction.PLA.action(context);

        // Assert
        verify(regA).set(86);
        verify(regStatus).setNegative(false);
        verify(regStatus).setZero(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testPullAccumulatorNegative() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(173);

        // Act
        Instruction.PLA.action(context);

        // Assert
        verify(regA).set(173);
        verify(regStatus).setNegative(true);
        verify(regStatus).setZero(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testPullAccumulatorZero() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0);

        // Act
        Instruction.PLA.action(context);

        // Assert
        verify(regA).set(0);
        verify(regStatus).setNegative(false);
        verify(regStatus).setZero(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testPullStatusRegister() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(0b1011_0010);

        // Act
        Instruction.PLP.action(context);

        // Assert
        verify(regStatus).set(0b1000_0010);
        verifyNoMoreInteractions(regStatus);
    }
}
