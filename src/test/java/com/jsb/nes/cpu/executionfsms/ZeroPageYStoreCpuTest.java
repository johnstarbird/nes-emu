package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.BaseCpuTest;
import com.jsb.nes.cpu.ExecutionContext;
import com.jsb.nes.cpu.register.Register;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ZeroPageYStoreCpuTest extends BaseCpuTest {

    @InjectMocks
    private ZeroPageYStoreFsm classUnderTest = new ZeroPageYStoreFsm();

    @Test
    public void testHappyPath() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0x84);
        when(registers.getY()).thenReturn(regY);

        doAnswer(invocation -> {
            int addrLow = invocation.getArgument(1);
            assertSame(regY, invocation.getArgument(2, Register.class));
            context.setEffectiveAddressLow(addrLow + 0x05);
            return null;
        }).when(fsmUtil).setEffectiveAddressLowIndexed(any(ExecutionContext.class), anyInt(), any(Register.class));

        doAnswer(invocation -> {
            context.setData(193);
            return null;
        }).when(action).accept(any(ExecutionContext.class));

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(4, cycleCount);
        verify(action).accept(any(ExecutionContext.class));
        verify(memory).write(0x0089, (byte) 193);
    }

    @Test
    public void testPageCross() {
        // Arrange
        when(fsmUtil.pcNextByte(any(ExecutionContext.class))).thenReturn(0xD7);
        when(registers.getY()).thenReturn(regY);

        doAnswer(invocation -> {
            int addrLow = invocation.getArgument(1);
            assertSame(regY, invocation.getArgument(2, Register.class));
            context.setEffectiveAddressLow((addrLow + 0x40) & 0xFF);
            context.pageCross = true;
            return null;
        }).when(fsmUtil).setEffectiveAddressLowIndexed(any(ExecutionContext.class), anyInt(), any(Register.class));

        doAnswer(invocation -> {
            context.setData(59);
            return null;
        }).when(action).accept(any(ExecutionContext.class));

        // Act
        int cycleCount = runCycles(classUnderTest, context);

        // Assert
        assertEquals(4, cycleCount);
        verify(action).accept(any(ExecutionContext.class));
        verify(memory).write(0x0017, (byte) 59);
    }
}
