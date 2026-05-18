package com.jsb.nes.ppu.register;

import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PpuMaskTest {

    @InjectMocks
    private PpuMask classUnderTest = new PpuMask();

    @Test
    public void testIsGrayscale() {
        // Arrange

        // Act
        classUnderTest.set(0b0000_0001);
        boolean value = classUnderTest.isGrayscale();

        // Assert
        assertTrue(value);
    }

    @Test
    public void testIsBackgroundLeft8Shown() {
        // Arrange

        // Act
        classUnderTest.set(0b0000_0010);
        boolean value = classUnderTest.isBackgroundLeft8Shown();

        // Assert
        assertTrue(value);
    }

    @Test
    public void testIsSpriteLeft8Shown() {
        // Arrange

        // Act
        classUnderTest.set(0b0000_0100);
        boolean value = classUnderTest.isSpriteLeft8Shown();

        // Assert
        assertTrue(value);
    }

    @Test
    public void testIsBackgroundRenderingEnabled() {
        // Arrange

        // Act
        classUnderTest.set(0b0000_1000);
        boolean value = classUnderTest.isBackgroundRenderingEnabled();

        // Assert
        assertTrue(value);
    }

    @Test
    public void testIsSpriteRenderingEnabled() {
        // Arrange

        // Act
        classUnderTest.set(0b0001_0000);
        boolean value = classUnderTest.isSpriteRenderingEnabled();

        // Assert
        assertTrue(value);
    }

    @Test
    public void testIsRedEmphasized() {
        // Arrange

        // Act
        classUnderTest.set(0b0010_0000);
        boolean value = classUnderTest.isRedEmphasized();

        // Assert
        assertTrue(value);
    }

    @Test
    public void testIsGreenEmphasized() {
        // Arrange

        // Act
        classUnderTest.set(0b0100_0000);
        boolean value = classUnderTest.isGreenEmphasized();

        // Assert
        assertTrue(value);
    }

    @Test
    public void testIsBlueEmphasized() {
        // Arrange

        // Act
        classUnderTest.set(0b1000_0000);
        boolean value = classUnderTest.isBlueEmphasized();

        // Assert
        assertTrue(value);
    }
    @Test
    public void testGetColorEmphasis() {
        // Arrange

        // Act
        classUnderTest.set(0b1110_0000);
        int value = classUnderTest.getColorEmphasis();

        // Assert
        assertEquals(7, value);
    }
}
