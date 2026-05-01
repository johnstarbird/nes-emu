package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.BaseCpuTest;
import com.jsb.nes.cpu.ExecutionContext;
import com.jsb.nes.cpu.register.Register;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ZeroPageXReadCpuTest extends BaseCpuTest {

    @InjectMocks
    private ZeroPageXReadFsm classUnderTest = new ZeroPageXReadFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x90);
        when(memory.read(0x00A8)).thenReturn((byte) 53);
        when(registers.getX()).thenReturn(regX);

        doAnswer(invocation -> {
            int addrLow = invocation.getArgument(1);
            assertSame(regX, invocation.getArgument(2, Register.class));
            context.setEffectiveAddressLow(addrLow + 0x18);
            return null;
        }).when(fsmUtil).setEffectiveAddressLowIndexed(any(ExecutionContext.class), anyInt(), any(Register.class));

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(4, cycleCount);
        InOrder checkOrder = inOrder(memory, action);
        verify(memory).read(0x00A8);
        verify(action).accept(any(ExecutionContext.class));
    }

    @Test
    public void testPageCross() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0xA0);
        when(memory.read(0x0018)).thenReturn((byte) 99);
        when(registers.getX()).thenReturn(regX);

        doAnswer(invocation -> {
            int addrLow = invocation.getArgument(1);
            assertSame(regX, invocation.getArgument(2, Register.class));
            context.setEffectiveAddressLow((addrLow + 0x78) & 0xFF);
            context.pageCross = true;
            return null;
        }).when(fsmUtil).setEffectiveAddressLowIndexed(any(ExecutionContext.class), anyInt(), any(Register.class));

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(4, cycleCount);
        assertTrue(context.pageCross);
        verify(memory).read(0x0018);
        verify(action).accept(any(ExecutionContext.class));
    }
}
