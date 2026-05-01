package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.BaseCpuTest;
import com.jsb.nes.cpu.ExecutionContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AbsoluteReadCpuTest extends BaseCpuTest {

    @InjectMocks
    private AbsoluteReadFsm classUnderTest = new AbsoluteReadFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x22, 0x03);
        when(memory.read(0x0322)).thenReturn((byte)25);

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(4, cycleCount);
        verify(memory).read(0x0322);
        verify(action).accept(any(ExecutionContext.class));
        assertEquals(25, context.getData());
    }
}
