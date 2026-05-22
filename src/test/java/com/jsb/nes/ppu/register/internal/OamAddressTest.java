package com.jsb.nes.ppu.register.internal;

import com.jsb.nes.ppu.Oam;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OamAddressTest {

    @Mock
    private Oam oam;

    @InjectMocks
    private OamAddress classUnderTest;

    @Test
    public void testBasicFunctionality() {
        // Arrange
        when(oam.read(120)).thenReturn(55);

        // Act
        classUnderTest.set(30);
        classUnderTest.writeAndIncrement(44);
        int nextAddress = classUnderTest.get();
        classUnderTest.set(120);
        int data = classUnderTest.read();

        // Assert
        assertEquals(31, nextAddress);
        verify(oam).write(30, 44);
        verify(oam).read(120);
        assertEquals(55, data);
    }

    @Test
    public void testAddressWraps() {
        // Arrange

        // Act
        classUnderTest.set(255);
        classUnderTest.writeAndIncrement(50);
        classUnderTest.writeAndIncrement(55);
        int address = classUnderTest.get();

        // Assert
        verify(oam).write(255, 50);
        verify(oam).write(0, 55);
        assertEquals(1, address);
    }
}
