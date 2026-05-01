package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.BaseCpuTest;
import com.jsb.nes.cpu.ExecutionContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class JumpSubCpuTest extends BaseCpuTest {

    @InjectMocks
    private JumpSubFsm classUnderTest = new JumpSubFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x11, 0x72);
        when(registers.getPc()).thenReturn(regPc);
        when(regPc.get()).thenReturn(0x63B2);

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(6, cycleCount);
        verify(fsmUtil).pushToStack(any(ExecutionContext.class), eq(0x63));
        verify(fsmUtil).pushToStack(any(ExecutionContext.class), eq(0xB2));
        verify(regPc).set(0x7211);
    }
}
