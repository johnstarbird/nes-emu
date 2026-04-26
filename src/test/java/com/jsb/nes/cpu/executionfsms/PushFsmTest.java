package com.jsb.nes.cpu.executionfsms;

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
public class PushFsmTest extends BaseFsmTest {

    @InjectMocks
    private PushFsm classUnderTest = new PushFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        context.setData(42);

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(3, cycleCount);
        verify(action).accept(any(ExecutionContext.class));
        verify(fsmUtil).pushToStack(any(ExecutionContext.class), eq(42));
    }
}
