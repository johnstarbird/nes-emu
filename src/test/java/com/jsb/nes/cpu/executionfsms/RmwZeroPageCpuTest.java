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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RmwZeroPageCpuTest extends BaseCpuTest {

    @InjectMocks
    private RmwZeroPageFsm classUnderTest = new RmwZeroPageFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0xAA);
        when(memory.read(0x00AA)).thenReturn((byte) 71);
        doAnswer(invocation -> {
            assertEquals(71, context.getData());
            context.setData(13);
            return null;
        }).when(action).accept(any(ExecutionContext.class));

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(5, cycleCount);
        InOrder checkOrder = inOrder(memory, action);
        checkOrder.verify(memory).read(0x00AA);
        checkOrder.verify(action).accept(any(ExecutionContext.class));
        checkOrder.verify(memory).write(0x00AA, (byte) 13);
    }
}
