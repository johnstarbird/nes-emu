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
public class PullCpuTest extends BaseCpuTest {

    @InjectMocks
    private PullFsm classUnderTest = new PullFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        when(fsmUtil.pullFromStack(any(ExecutionContext.class))).thenReturn(57);

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(4, cycleCount);
        verify(action).accept(any(ExecutionContext.class));
        assertEquals(57, context.getData());
    }
}
