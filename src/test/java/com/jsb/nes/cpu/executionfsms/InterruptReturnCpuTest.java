package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.BaseCpuTest;
import com.jsb.nes.cpu.ExecutionContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.jsb.nes.cpu.StatusRegister.FLAG_1;
import static com.jsb.nes.cpu.StatusRegister.FLAG_B;
import static com.jsb.nes.cpu.StatusRegister.FLAG_CARRY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class InterruptReturnCpuTest extends BaseCpuTest {

    @InjectMocks
    private InterruptReturnFsm classUnderTest = new InterruptReturnFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        when(registers.getPc()).thenReturn(regPc);
        when(registers.getStatus()).thenReturn(regStatus);
        when(fsmUtil.pullFromStack(any(ExecutionContext.class))).thenReturn(FLAG_CARRY, 0x26, 0x76);

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(6, cycleCount);
        verify(fsmUtil, times(3)).pullFromStack(any(ExecutionContext.class));
        verify(regStatus).set(FLAG_CARRY);
        verify(regPc).set(0x7626);
    }
}
