package com.jsb.nes.ppu;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SpriteSorterTest {

    @Mock
    private Oam oam;

    private Oam.SpriteAttributes[] sprites = new Oam.SpriteAttributes[64];

    @InjectMocks
    public SpriteSorter classUnderTest;

    @BeforeEach
    public void init() {
        for (int i = 0; i < 64; i++) {
            sprites[i] = mock(Oam.SpriteAttributes.class);
            when(sprites[i].getYPosition()).thenReturn(255);
            when(oam.getSpriteAttributes(i)).thenReturn(sprites[i]);
        }
    }

    @Test
    public void testBasics() {
        // Arrange
        when(sprites[4].getYPosition()).thenReturn(5);
        when(sprites[10].getYPosition()).thenReturn(2);
        when(sprites[15].getYPosition()).thenReturn(7);
        when(sprites[30].getYPosition()).thenReturn(50);

        // Act
        classUnderTest.evaluate(true);
        Oam.SpriteAttributes[] line2 = classUnderTest.getSprites(2);    // Don't forget the delay
        Oam.SpriteAttributes[] line3 = classUnderTest.getSprites(3);
        Oam.SpriteAttributes[] line6 = classUnderTest.getSprites(6);
        Oam.SpriteAttributes[] line8 = classUnderTest.getSprites(8);
        Oam.SpriteAttributes[] line10 = classUnderTest.getSprites(10);
        Oam.SpriteAttributes[] line11 = classUnderTest.getSprites(11);
        Oam.SpriteAttributes[] line14 = classUnderTest.getSprites(14);
        Oam.SpriteAttributes[] line16 = classUnderTest.getSprites(16);
        Oam.SpriteAttributes[] line50 = classUnderTest.getSprites(50);
        Oam.SpriteAttributes[] line51 = classUnderTest.getSprites(51);
        Oam.SpriteAttributes[] line58 = classUnderTest.getSprites(58);
        Oam.SpriteAttributes[] line59 = classUnderTest.getSprites(59);

        // Assert
        assertEquals(0, line2.length);
        assertLine(line3, 10);
        assertLine(line6, 10, 4);
        assertLine(line8, 15, 10, 4);
        assertLine(line10, 15, 10, 4);
        assertLine(line11, 15, 4);
        assertLine(line14, 15);
        assertEquals(0, line16.length);
        assertEquals(0, line50.length);
        assertLine(line51, 30);
        assertLine(line58, 30);
        assertEquals(0, line59.length);
    }

    @Test
    public void test8x16Sprites() {
        // Arrange
        when(sprites[24].getYPosition()).thenReturn(80);
        when(sprites[11].getYPosition()).thenReturn(90);

        // Act
        classUnderTest.evaluate(false);
        Oam.SpriteAttributes[] line80 = classUnderTest.getSprites(80);
        Oam.SpriteAttributes[] line81 = classUnderTest.getSprites(81);
        Oam.SpriteAttributes[] line90 = classUnderTest.getSprites(90);
        Oam.SpriteAttributes[] line91 = classUnderTest.getSprites(91);
        Oam.SpriteAttributes[] line96 = classUnderTest.getSprites(96);
        Oam.SpriteAttributes[] line97 = classUnderTest.getSprites(97);
        Oam.SpriteAttributes[] line106 = classUnderTest.getSprites(106);
        Oam.SpriteAttributes[] line107 = classUnderTest.getSprites(107);

        // Assert
        assertEquals(0, line80.length);
        assertLine(line81, 24);
        assertLine(line90, 24);
        assertLine(line91, 24, 11);
        assertLine(line96, 24, 11);
        assertLine(line97, 11);
        assertLine(line106, 11);
        assertEquals(0, line107.length);
    }

    @Test
    public void testTruncatedSprite() {
        // Arrange
        when(sprites[60].getYPosition()).thenReturn(230);

        // Act
        classUnderTest.evaluate(false);
        Oam.SpriteAttributes[] line230 = classUnderTest.getSprites(230);
        Oam.SpriteAttributes[] line231 = classUnderTest.getSprites(231);
        Oam.SpriteAttributes[] line239 = classUnderTest.getSprites(239);

        // Assert
        assertEquals(0, line230.length);
        assertLine(line231, 60);
        assertLine(line239, 60);
    }

    @Test
    public void testOverflow() {
        // Arrange
        // Note:  Sprites are evaluated in id order, but overflow should be reported at the
        // first scanline where it happens.  The first set of sprites will be evaluated first
        // and will also overflow, but that will happen later in the frame.
        when(sprites[10].getYPosition()).thenReturn(170);
        when(sprites[11].getYPosition()).thenReturn(170);
        when(sprites[12].getYPosition()).thenReturn(170);
        when(sprites[13].getYPosition()).thenReturn(170);
        when(sprites[14].getYPosition()).thenReturn(171);
        when(sprites[15].getYPosition()).thenReturn(171);
        when(sprites[16].getYPosition()).thenReturn(171);
        when(sprites[17].getYPosition()).thenReturn(171);
        when(sprites[18].getYPosition()).thenReturn(171);

        when(sprites[20].getYPosition()).thenReturn(70);
        when(sprites[21].getYPosition()).thenReturn(70);
        when(sprites[22].getYPosition()).thenReturn(70);
        when(sprites[23].getYPosition()).thenReturn(70);
        when(sprites[24].getYPosition()).thenReturn(71);
        when(sprites[25].getYPosition()).thenReturn(71);
        when(sprites[26].getYPosition()).thenReturn(71);
        when(sprites[27].getYPosition()).thenReturn(71);
        when(sprites[5].getYPosition()).thenReturn(75);

        // Act
        classUnderTest.evaluate(true);
        Oam.SpriteAttributes[] line72 = classUnderTest.getSprites(72);
        Oam.SpriteAttributes[] line76 = classUnderTest.getSprites(76);
        boolean is72Overflow = classUnderTest.isOverflow(72);
        boolean is76Overflow = classUnderTest.isOverflow(76);

        // Assert
        assertLine(line72, 27, 26, 25, 24, 23, 22, 21, 20);
        assertLine(line76, 26, 25, 24, 23, 22, 21, 20, 5);
        assertFalse(is72Overflow);
        assertTrue(is76Overflow);
    }

    private void assertLine(Oam.SpriteAttributes[] line, int ... expectedSprites) {
        assertEquals(expectedSprites.length, line.length);
        for (int i = 0; i < line.length; i++) {
            assertSame(sprites[expectedSprites[i]], line[i]);
        }
    }
}
