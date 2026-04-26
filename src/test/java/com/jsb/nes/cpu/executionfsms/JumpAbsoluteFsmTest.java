package com.jsb.nes.cpu.executionfsms;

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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class JumpAbsoluteFsmTest extends BaseFsmTest {

    @InjectMocks
    private JumpAbsoluteFsm classUnderTest = new JumpAbsoluteFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x33, 0x73);
        when(registers.getPc()).thenReturn(regPc);

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(3, cycleCount);
        verify(regPc).set(0x7333);
    }
}
