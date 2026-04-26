package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionContext;
import com.jsb.nes.cpu.Interrupt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.jsb.nes.cpu.StatusRegister.FLAG_1;
import static com.jsb.nes.cpu.StatusRegister.FLAG_B;
import static com.jsb.nes.cpu.StatusRegister.FLAG_CARRY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class InterruptReturnFsmTest extends BaseFsmTest {

    @InjectMocks
    private InterruptReturnFsm classUnderTest = new InterruptReturnFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        when(registers.getPc()).thenReturn(regPc);
        when(registers.getStatus()).thenReturn(regStatus);
        when(fsmUtil.pullFromStack(any(ExecutionContext.class))).thenReturn(FLAG_CARRY | FLAG_1 | FLAG_B, 0x26, 0x76);

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(6, cycleCount);
        verify(fsmUtil, times(3)).pullFromStack(any(ExecutionContext.class));
        verify(regStatus).set(FLAG_CARRY | FLAG_1 | FLAG_B);
        verify(regPc).set(0x7626);
    }
}
