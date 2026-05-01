package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.BaseCpuTest;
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
public class RmwAbsoluteCpuTest extends BaseCpuTest {

    @InjectMocks
    private RmwAbsoluteFsm classUnderTest = new RmwAbsoluteFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x75, 0x04);
        when(memory.read(0x0475)).thenReturn((byte) 77);
        doAnswer(invocation -> {
            assertEquals(77, context.getData());
            context.setData(28);
            return null;
        }).when(action).accept(any(ExecutionContext.class));

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(6, cycleCount);
        InOrder checkOrder = inOrder(memory, action);
        checkOrder.verify(memory).read(0x0475);
        checkOrder.verify(action).accept(any(ExecutionContext.class));
        checkOrder.verify(memory).write(0x0475, (byte) 28);
    }
}
