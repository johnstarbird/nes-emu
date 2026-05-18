package com.jsb.nes.ppu.register;

import com.jsb.nes.common.BitfieldRegister8;
import com.jsb.nes.ppu.register.common.AddressIncrementControl;
import com.jsb.nes.ppu.register.common.RegisterLatch;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class PpuStatusTest {

    @Mock
    RegisterLatch registerLatch;

    @InjectMocks
    private PpuStatus classUnderTest;

    @Test
    public void testSetSpriteOverflowTrue() {
        // Arrange
        classUnderTest.set(0);

        // Act
        classUnderTest.setSpriteOverflow(true);
        int value = classUnderTest.get();

        // Assert
        assertEquals(0b0010_0000, value);
    }

    @Test
    public void testSetSpriteOverflowFalse() {
        // Arrange
        classUnderTest.set(0b1110_0000);

        // Act
        classUnderTest.setSpriteOverflow(false);
        int value = classUnderTest.get();

        // Assert
        assertEquals(0b1100_0000, value);
    }

    @Test
    public void testSetSprite0HitTrue() {
        // Arrange
        classUnderTest.set(0);

        // Act
        classUnderTest.setSprite0Hit(true);
        int value = classUnderTest.get();

        // Assert
        assertEquals(0b0100_0000, value);
    }

    @Test
    public void testSetSprite0HitFalse() {
        // Arrange
        classUnderTest.set(0b1110_0000);

        // Act
        classUnderTest.setSprite0Hit(false);
        int value = classUnderTest.get();

        // Assert
        assertEquals(0b1010_0000, value);
    }

    @Test
    public void testSetVBlankTrue() {
        // Arrange
        classUnderTest.set(0);

        // Act
        classUnderTest.setVBlank(true);
        int value = classUnderTest.get();

        // Assert
        assertEquals(0b1000_0000, value);
    }

    @Test
    public void testSetVBlankFalse() {
        // Arrange
        classUnderTest.set(0b1110_0000);

        // Act
        classUnderTest.setVBlank(false);
        int value = classUnderTest.get();

        // Assert
        assertEquals(0b0110_0000, value);
    }

    @Test
    public void testGet() {
        // Arrange
        classUnderTest.set(0b1110_0000);

        // Act
        int value1 = classUnderTest.get();
        int value2 = classUnderTest.get();

        // Assert
        assertEquals(0b1110_0000, value1);
        assertEquals(0b0110_0000, value2);
        verify(registerLatch, times(2)).clearLatch();
    }
}
