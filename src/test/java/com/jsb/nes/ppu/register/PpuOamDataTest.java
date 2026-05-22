package com.jsb.nes.ppu.register;

import com.jsb.nes.ppu.register.internal.OamAddress;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PpuOamDataTest {

    @Mock
    private OamAddress oamAddress;

    @InjectMocks
    private PpuOamData classUnderTest;

    @Test
    public void testBasics() {
        // Arrange
        when(oamAddress.read()).thenReturn(15);

        // Act
        classUnderTest.set(32);
        int addr = classUnderTest.get();

        // Assert
        verify(oamAddress).writeAndIncrement(32);
        assertEquals(15, addr);
    }
}
