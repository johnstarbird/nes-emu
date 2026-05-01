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
 * Arithmetic instructions:
 * - Test ADC.  Just do basic SBC, because it's literally the opposite of ADC.
 * - Test CMP.  Only do basic CPX and CPY to make sure they're hitting the right registers.
 * - INC, INX, INY, DEC, DEX, DEY
 */
@ExtendWith(MockitoExtension.class)
public class ArithmeticInstructionTest extends BaseCpuTest {

    @Test
    public void testAdcBasic() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regA.get()).thenReturn(20);
        when(regStatus.getCarry()).thenReturn(0);
        context.setData(35);

        // Act
        Instruction.ADC.action(context);

        // Assert
        verify(regA).set(55);
        verify(regStatus).getCarry();
        verify(regStatus).setCarry(false);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verify(regStatus).setOverflow(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testSbcBasic() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regA.get()).thenReturn(50);
        when(regStatus.getCarry()).thenReturn(1);   // Carry for SBC has inverted meaning
        context.setData(35);

        // Act
        Instruction.SBC.action(context);

        // Assert
        verify(regA).set(15);
        verify(regStatus).getCarry();
        verify(regStatus).setCarry(true);   // Again, inverted carry
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verify(regStatus).setOverflow(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testAdcWithCarry() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regA.get()).thenReturn(20);
        when(regStatus.getCarry()).thenReturn(1);
        context.setData(35);

        // Act
        Instruction.ADC.action(context);

        // Assert
        verify(regA).set(56);
        verify(regStatus).getCarry();
        verify(regStatus).setCarry(false);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verify(regStatus).setOverflow(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testAdcWithCarryOut() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regA.get()).thenReturn(156);
        when(regStatus.getCarry()).thenReturn(0);
        context.setData(120);

        // Act
        Instruction.ADC.action(context);

        // Assert
        verify(regA).set(20);
        verify(regStatus).getCarry();
        verify(regStatus).setCarry(true);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verify(regStatus).setOverflow(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testAdcWithZeroResult() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regA.get()).thenReturn(30);
        when(regStatus.getCarry()).thenReturn(0);
        context.setData(226);   // AKA -30

        // Act
        Instruction.ADC.action(context);

        // Assert
        verify(regA).set(0);
        verify(regStatus).getCarry();
        verify(regStatus).setCarry(true);
        verify(regStatus).setZero(true);
        verify(regStatus).setNegative(false);
        verify(regStatus).setOverflow(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testAdcWithZeroPlusZero() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regA.get()).thenReturn(0);
        when(regStatus.getCarry()).thenReturn(0);
        context.setData(0);

        // Act
        Instruction.ADC.action(context);

        // Assert
        verify(regA).set(0);
        verify(regStatus).getCarry();
        verify(regStatus).setCarry(false);
        verify(regStatus).setZero(true);
        verify(regStatus).setNegative(false);
        verify(regStatus).setOverflow(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testAdcWithNegativeResult() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regA.get()).thenReturn(20);
        when(regStatus.getCarry()).thenReturn(0);
        context.setData(226);   // = -30

        // Act
        Instruction.ADC.action(context);

        // Assert
        verify(regA).set(246);  // = -10
        verify(regStatus).getCarry();
        verify(regStatus).setCarry(false);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(true);
        verify(regStatus).setOverflow(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testAdcWithPositiveOverflow() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regA.get()).thenReturn(70);
        when(regStatus.getCarry()).thenReturn(0);
        context.setData(80);

        // Act
        Instruction.ADC.action(context);

        // Assert
        verify(regA).set(150);
        verify(regStatus).getCarry();
        verify(regStatus).setCarry(false);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(true);
        verify(regStatus).setOverflow(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testAdcWithNegativeOverflow() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regA.get()).thenReturn(180);   // = -76
        when(regStatus.getCarry()).thenReturn(0);
        context.setData(130);   // = -126

        // Act
        Instruction.ADC.action(context);

        // Assert
        verify(regA).set(54);
        verify(regStatus).getCarry();
        verify(regStatus).setCarry(true);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verify(regStatus).setOverflow(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testAdcWithNegativeOverflowToZero() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regA.get()).thenReturn(128);   // = -128
        when(regStatus.getCarry()).thenReturn(0);
        context.setData(128);   // = -128

        // Act
        Instruction.ADC.action(context);

        // Assert
        verify(regA).set(0);
        verify(regStatus).getCarry();
        verify(regStatus).setCarry(true);
        verify(regStatus).setZero(true);
        verify(regStatus).setNegative(false);
        verify(regStatus).setOverflow(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testCmpLessThan() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regA.get()).thenReturn(10);
        context.setData(90);

        // Act
        Instruction.CMP.action(context);

        // Assert
        verify(regA, never()).set(anyInt());
        verify(regStatus).setCarry(false);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testCmpLessThanNotNegative() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regA.get()).thenReturn(10);
        context.setData(250);

        // Act
        Instruction.CMP.action(context);

        // Assert
        verify(regA, never()).set(anyInt());
        verify(regStatus).setCarry(false);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testCmpEqual() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regA.get()).thenReturn(33);
        context.setData(33);

        // Act
        Instruction.CMP.action(context);

        // Assert
        verify(regA, never()).set(anyInt());
        verify(regStatus).setCarry(true);
        verify(regStatus).setZero(true);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testCmpGreaterThan() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regA.get()).thenReturn(42);
        context.setData(17);

        // Act
        Instruction.CMP.action(context);

        // Assert
        verify(regA, never()).set(anyInt());
        verify(regStatus).setCarry(true);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testCmpGreaterThanNegative() {
        // Arrange
        when(registers.getA()).thenReturn(regA);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regA.get()).thenReturn(230);
        context.setData(21);

        // Act
        Instruction.CMP.action(context);

        // Assert
        verify(regA, never()).set(anyInt());
        verify(regStatus).setCarry(true);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testCpxBasic() {
        // Arrange
        when(registers.getX()).thenReturn(regX);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regX.get()).thenReturn(80);
        context.setData(22);

        // Act
        Instruction.CPX.action(context);

        // Assert
        verify(regX, never()).set(anyInt());
        verify(regStatus).setCarry(true);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testCpyBasic() {
        // Arrange
        when(registers.getY()).thenReturn(regY);
        when(registers.getStatus()).thenReturn(regStatus);
        when(regY.get()).thenReturn(80);
        context.setData(22);

        // Act
        Instruction.CPY.action(context);

        // Assert
        verify(regY, never()).set(anyInt());
        verify(regStatus).setCarry(true);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testIncPositive() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(78);

        // Act
        Instruction.INC.action(context);

        // Assert
        assertEquals(79, context.getData());
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }
    @Test
    public void testIncNegative() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(155);

        // Act
        Instruction.INC.action(context);

        // Assert
        assertEquals(156, context.getData());
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testIncZero() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(255);

        // Act
        Instruction.INC.action(context);

        // Assert
        assertEquals(0, context.getData());
        verify(regStatus).setZero(true);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testInxPositive() {
        // Arrange
        when(registers.getX()).thenReturn(regX);
        when(regX.get()).thenReturn(78);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.INX.action(context);

        // Assert
        verify(regX).set(79);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }
    @Test
    public void testInxNegative() {
        // Arrange
        when(registers.getX()).thenReturn(regX);
        when(regX.get()).thenReturn(155);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.INX.action(context);

        // Assert
        verify(regX).set(156);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testInxZero() {
        // Arrange
        when(registers.getX()).thenReturn(regX);
        when(regX.get()).thenReturn(255);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.INX.action(context);

        // Assert
        verify(regX).set(0);
        verify(regStatus).setZero(true);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testInyPositive() {
        // Arrange
        when(registers.getY()).thenReturn(regY);
        when(regY.get()).thenReturn(78);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.INY.action(context);

        // Assert
        verify(regY).set(79);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }
    @Test
    public void testInyNegative() {
        // Arrange
        when(registers.getY()).thenReturn(regY);
        when(regY.get()).thenReturn(155);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.INY.action(context);

        // Assert
        verify(regY).set(156);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testInyZero() {
        // Arrange
        when(registers.getY()).thenReturn(regY);
        when(regY.get()).thenReturn(255);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.INY.action(context);

        // Assert
        verify(regY).set(0);
        verify(regStatus).setZero(true);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testDecPositive() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(78);

        // Act
        Instruction.DEC.action(context);

        // Assert
        assertEquals(77, context.getData());
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }
    @Test
    public void testDecNegative() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(155);

        // Act
        Instruction.DEC.action(context);

        // Assert
        assertEquals(154, context.getData());
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testDecZero() {
        // Arrange
        when(registers.getStatus()).thenReturn(regStatus);
        context.setData(1);

        // Act
        Instruction.DEC.action(context);

        // Assert
        assertEquals(0, context.getData());
        verify(regStatus).setZero(true);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testDexPositive() {
        // Arrange
        when(registers.getX()).thenReturn(regX);
        when(regX.get()).thenReturn(78);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.DEX.action(context);

        // Assert
        verify(regX).set(77);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }
    @Test
    public void testDexNegative() {
        // Arrange
        when(registers.getX()).thenReturn(regX);
        when(regX.get()).thenReturn(155);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.DEX.action(context);

        // Assert
        verify(regX).set(154);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testDexZero() {
        // Arrange
        when(registers.getX()).thenReturn(regX);
        when(regX.get()).thenReturn(1);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.DEX.action(context);

        // Assert
        verify(regX).set(0);
        verify(regStatus).setZero(true);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testDeyPositive() {
        // Arrange
        when(registers.getY()).thenReturn(regY);
        when(regY.get()).thenReturn(78);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.DEY.action(context);

        // Assert
        verify(regY).set(77);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }
    @Test
    public void testDeyNegative() {
        // Arrange
        when(registers.getY()).thenReturn(regY);
        when(regY.get()).thenReturn(155);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.DEY.action(context);

        // Assert
        verify(regY).set(154);
        verify(regStatus).setZero(false);
        verify(regStatus).setNegative(true);
        verifyNoMoreInteractions(regStatus);
    }

    @Test
    public void testDeyZero() {
        // Arrange
        when(registers.getY()).thenReturn(regY);
        when(regY.get()).thenReturn(1);
        when(registers.getStatus()).thenReturn(regStatus);

        // Act
        Instruction.DEY.action(context);

        // Assert
        verify(regY).set(0);
        verify(regStatus).setZero(true);
        verify(regStatus).setNegative(false);
        verifyNoMoreInteractions(regStatus);
    }
}
