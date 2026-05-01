package com.jsb.nes.cpu.instructions;

import com.jsb.nes.cpu.BaseCpuTest;
import com.jsb.nes.cpu.Instruction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Test set and clear status register instructions
 */
@ExtendWith(MockitoExtension.class)
public class StatusInstructionTest extends BaseCpuTest {
    @Test
    public void testClearCarry() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.CLC.action(context);

        // Assert
        verify(regStatus).setCarry(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testClearDecimal() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.CLD.action(context);

        // Assert
        verify(regStatus).setDecimal(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testClearInterruptDisable() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.CLI.action(context);

        // Assert
        verify(regStatus).setInterruptDisable(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testClearOverflow() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.CLV.action(context);

        // Assert
        verify(regStatus).setOverflow(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testSetCarry() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.SEC.action(context);

        // Assert
        verify(regStatus).setCarry(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testSetDecimal() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.SED.action(context);

        // Assert
        verify(regStatus).setDecimal(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testSetInterruptDisable() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.SEI.action(context);

        // Assert
        verify(regStatus).setInterruptDisable(true);
        verifyNoMoreInteractions(regStatus);
    }
}
