package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ZeroPageReadFsmTest extends BaseFsmTest {

    @InjectMocks
    private RmwZeroPageFsm classUnderTest = new RmwZeroPageFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x5E);
        when(memory.read(0x005E)).thenReturn((byte) 92);

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(5, cycleCount);
        verify(memory).read(0x005E);
        verify(action).accept(any(ExecutionContext.class));
        assertEquals(92, context.getData());
    }
}
