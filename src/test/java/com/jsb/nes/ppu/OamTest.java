package com.jsb.nes.ppu;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OamTest {

    private Oam classUnderTest;

    @BeforeEach
    public void setup() {
        classUnderTest = new Oam();
    }

    @Test
    public void basicOamTest() {
        // Arrange
        classUnderTest.write(20, 40);
        classUnderTest.write(21, 0b1001_1001);
        classUnderTest.write(22, 0b1000_0001);
        classUnderTest.write(23, 112);

        // Act
        int byte1 = classUnderTest.read(20);
        int byte2 = classUnderTest.read(21);
        int byte3 = classUnderTest.read(22);
        int byte4 = classUnderTest.read(23);
        Oam.SpriteAttributes sprite = classUnderTest.getSpriteAttributes(5);

        // Assert
        assertEquals(40, byte1);
        assertEquals(0b1001_1001, byte2);
        assertEquals(0b1000_0001, byte3);
        assertEquals(112, byte4);

        assertEquals(40, sprite.getYPosition());
        assertEquals(0b1001_1001, sprite.get8x8TileId());
        assertEquals(1, sprite.getTileBankId());
        assertEquals(0b0100_1100, sprite.get8x16TileId());
        assertEquals(1, sprite.getPaletteId());
        assertFalse(sprite.isPriority());
        assertFalse(sprite.isFlipHorizontal());
        assertTrue(sprite.isFlipVertical());
        assertEquals(112, sprite.getXPosition());
    }


    @Test
    public void inverseBasicOamTest() {
        // Arrange
        classUnderTest.write(20, 180);
        classUnderTest.write(21, 0b0110_0110);
        classUnderTest.write(22, 0b0110_0010);
        classUnderTest.write(23, 11);

        // Act
        int byte1 = classUnderTest.read(20);
        int byte2 = classUnderTest.read(21);
        int byte3 = classUnderTest.read(22);
        int byte4 = classUnderTest.read(23);
        Oam.SpriteAttributes sprite = classUnderTest.getSpriteAttributes(5);

        // Assert
        assertEquals(180, byte1);
        assertEquals(0b0110_0110, byte2);
        assertEquals(0b0110_0010, byte3);
        assertEquals(11, byte4);

        assertEquals(180, sprite.getYPosition());
        assertEquals(0b0110_0110, sprite.get8x8TileId());
        assertEquals(0, sprite.getTileBankId());
        assertEquals(0b0011_0011, sprite.get8x16TileId());
        assertEquals(2, sprite.getPaletteId());
        assertTrue(sprite.isPriority());
        assertTrue(sprite.isFlipHorizontal());
        assertFalse(sprite.isFlipVertical());
        assertEquals(11, sprite.getXPosition());
    }
}
