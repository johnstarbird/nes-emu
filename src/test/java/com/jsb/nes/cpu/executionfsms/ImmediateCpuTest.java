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

public class ImmediateCpuTest extends BaseCpuTest {

    @InjectMocks
    private ImmediateFsm classUnderTest = new ImmediateFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x66);

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(2, cycleCount);
        assertEquals(0x66, context.getData());
        verify(action).accept(any(ExecutionContext.class));
    }
}
