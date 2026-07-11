package com.jsb.nes.ppu;

import com.jsb.nes.ppu.Oam.SpriteAttributes;
import com.jsb.nes.ppu.register.PpuCtrl;
import com.jsb.nes.ppu.register.PpuMask;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import static com.jsb.nes.ppu.PpuConstants.SPRITE_FLAG;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PpuSpriteRendererTest {

    @Mock
    private SpriteSorter spriteSorter;
    @Mock
    private PpuRegisters ppuRegisters;
    @Mock
    private PpuCtrl ppuCtrl;
    @Mock
    private PpuMask ppuMask;
    @Mock
    private PpuRenderHelper renderHelper;

    private PpuContext context;

    @InjectMocks
    public PpuSpriteRenderer classUnderTest;

    @BeforeEach
    public void setup() {
        context = new PpuContext();
        context.currentScanline = 100;
        context.spritePalette = new int[][] {
                { 0x01808080, 0x00440000, 0x00004400, 0x00000044},
                { 0x01808080, 0x00880000, 0x00008800, 0x00000088},
                { 0x01808080, 0x00CC0000, 0x0000CC00, 0x000000CC},
                { 0x01808080, 0x00FF0000, 0x0000FF00, 0x000000FF},
        };
        when(ppuRegisters.getPpuCtrl()).thenReturn(ppuCtrl);
    }

    @Test
    public void testFrameInit() {
        // Arrange

        // Act
        classUnderTest.initFrame();

        // Assert
        verify(ppuCtrl).getSpriteSize();
        verify(ppuCtrl).getSpritePatternTableId();
        verify(spriteSorter).evaluate(true);
    }

    @Test
    public void testFrameInitFor8x16() {
        // Arrange
        when(ppuCtrl.getSpriteSize()).thenReturn(1);

        // Act
        classUnderTest.initFrame();

        // Assert
        verify(ppuCtrl).getSpriteSize();
        verify(ppuCtrl).getSpritePatternTableId();
        verify(spriteSorter).evaluate(false);
    }

    @Test
    public void testNoSprites() {
        // Arrange
        when(ppuRegisters.getPpuMask()).thenReturn(ppuMask);
        when(ppuMask.isSpriteRenderingEnabled()).thenReturn(true);
        when(ppuMask.isSpriteLeft8Shown()).thenReturn(true);
        when(spriteSorter.getSprites(100)).thenReturn(new SpriteAttributes[0]);
        Arrays.fill(context.spriteScanline, SPRITE_FLAG);   // Also verify that previous line is cleared

        // Act
        classUnderTest.initFrame();
        classUnderTest.renderScanline(context);

        // Assert
        for (int i = 0; i < 255; i++) {
            assertEquals(0, context.spriteScanline[i]);
        }
    }

    @Test
    public void testBasicSprites() {
        // Arrange
        when(ppuRegisters.getPpuMask()).thenReturn(ppuMask);
        when(ppuMask.isSpriteRenderingEnabled()).thenReturn(true);
        when(ppuMask.isSpriteLeft8Shown()).thenReturn(true);
        SpriteAttributes sprite = new SpriteAttributes(95, 30, 2, 200, false);
        when(spriteSorter.getSprites(100)).thenReturn(new SpriteAttributes[]{sprite});
        when(renderHelper.getTileColorMapping(0, 30, 4))
                .thenReturn(new int[]{0, 1, 2, 3, 0, 1, 2, 3});

        // Act
        classUnderTest.initFrame();
        classUnderTest.renderScanline(context);

        // Assert
        assertEquals(0x05808080, context.spriteScanline[200]);
        assertEquals(0x04CC0000, context.spriteScanline[201]);
        assertEquals(0x0400CC00, context.spriteScanline[202]);
        assertEquals(0x040000CC, context.spriteScanline[203]);
        assertEquals(0x05808080, context.spriteScanline[204]);
        assertEquals(0x04CC0000, context.spriteScanline[205]);
        assertEquals(0x0400CC00, context.spriteScanline[206]);
        assertEquals(0x040000CC, context.spriteScanline[207]);
    }

    @Test
    public void testSpritesDisabled() {
        // Arrange
        when(ppuRegisters.getPpuMask()).thenReturn(ppuMask);
        when(ppuMask.isSpriteRenderingEnabled()).thenReturn(false);

        // Act
        classUnderTest.initFrame();
        classUnderTest.renderScanline(context);

        // Assert
        for (int i = 0; i < 255; i++) {
            assertEquals(0, context.spriteScanline[i]);
        }
    }

    @Test
    public void testSpritesLeft8Disabled() {
        // Arrange
        when(ppuRegisters.getPpuMask()).thenReturn(ppuMask);
        when(ppuMask.isSpriteRenderingEnabled()).thenReturn(true);
        when(ppuMask.isSpriteLeft8Shown()).thenReturn(false);
        SpriteAttributes sprite = new SpriteAttributes(95, 30, 2, 5, false);
        when(spriteSorter.getSprites(100)).thenReturn(new SpriteAttributes[]{sprite});
        when(renderHelper.getTileColorMapping(0, 30, 4))
                .thenReturn(new int[]{0, 1, 2, 3, 0, 1, 2, 3});

        // Act
        classUnderTest.initFrame();
        classUnderTest.renderScanline(context);

        // Assert
        assertEquals(0, context.spriteScanline[5]);
        assertEquals(0, context.spriteScanline[6]);
        assertEquals(0, context.spriteScanline[7]);
        assertEquals(0x040000CC, context.spriteScanline[8]);
        assertEquals(0x05808080, context.spriteScanline[9]);
        assertEquals(0x04CC0000, context.spriteScanline[10]);
        assertEquals(0x0400CC00, context.spriteScanline[11]);
        assertEquals(0x040000CC, context.spriteScanline[12]);
    }
    @Test
    public void testSpritesSprite0() {
        // Arrange
        when(ppuRegisters.getPpuMask()).thenReturn(ppuMask);
        when(ppuMask.isSpriteRenderingEnabled()).thenReturn(true);
        when(ppuMask.isSpriteLeft8Shown()).thenReturn(true);
        SpriteAttributes sprite = new SpriteAttributes(95, 30, 2, 200, true);
        when(spriteSorter.getSprites(100)).thenReturn(new SpriteAttributes[]{sprite});
        when(renderHelper.getTileColorMapping(0, 30, 4))
                .thenReturn(new int[]{0, 1, 2, 3, 0, 1, 2, 3});

        // Act
        classUnderTest.initFrame();
        classUnderTest.renderScanline(context);

        // Assert
        assertEquals(0x0D808080, context.spriteScanline[200]);
        assertEquals(0x0CCC0000, context.spriteScanline[201]);
        assertEquals(0x0C00CC00, context.spriteScanline[202]);
        assertEquals(0x0C0000CC, context.spriteScanline[203]);
        assertEquals(0x0D808080, context.spriteScanline[204]);
        assertEquals(0x0CCC0000, context.spriteScanline[205]);
        assertEquals(0x0C00CC00, context.spriteScanline[206]);
        assertEquals(0x0C0000CC, context.spriteScanline[207]);
    }

    @Test
    public void testSpritesLowPriority() {
        // Arrange
        when(ppuRegisters.getPpuMask()).thenReturn(ppuMask);
        when(ppuMask.isSpriteRenderingEnabled()).thenReturn(true);
        when(ppuMask.isSpriteLeft8Shown()).thenReturn(true);
        SpriteAttributes sprite = new SpriteAttributes(95, 30, 0b0010_0001, 200, false);
        when(spriteSorter.getSprites(100)).thenReturn(new SpriteAttributes[]{sprite});
        when(renderHelper.getTileColorMapping(0, 30, 4))
                .thenReturn(new int[]{0, 1, 2, 3, 0, 1, 2, 3});

        // Act
        classUnderTest.initFrame();
        classUnderTest.renderScanline(context);

        // Assert
        assertEquals(0x07808080, context.spriteScanline[200]);
        assertEquals(0x06880000, context.spriteScanline[201]);
        assertEquals(0x06008800, context.spriteScanline[202]);
        assertEquals(0x06000088, context.spriteScanline[203]);
        assertEquals(0x07808080, context.spriteScanline[204]);
        assertEquals(0x06880000, context.spriteScanline[205]);
        assertEquals(0x06008800, context.spriteScanline[206]);
        assertEquals(0x06000088, context.spriteScanline[207]);
    }

    @Test
    public void testSpritesXFlip() {
        // Arrange
        when(ppuRegisters.getPpuMask()).thenReturn(ppuMask);
        when(ppuMask.isSpriteRenderingEnabled()).thenReturn(true);
        when(ppuMask.isSpriteLeft8Shown()).thenReturn(true);
        SpriteAttributes sprite = new SpriteAttributes(95, 30, 0b0100_0010, 200, false);
        when(spriteSorter.getSprites(100)).thenReturn(new SpriteAttributes[]{sprite});
        when(renderHelper.getTileColorMapping(0, 30, 4))
                .thenReturn(new int[]{0, 1, 2, 3, 0, 1, 2, 3});

        // Act
        classUnderTest.initFrame();
        classUnderTest.renderScanline(context);

        // Assert
        assertEquals(0x040000CC, context.spriteScanline[200]);
        assertEquals(0x0400CC00, context.spriteScanline[201]);
        assertEquals(0x04CC0000, context.spriteScanline[202]);
        assertEquals(0x05808080, context.spriteScanline[203]);
        assertEquals(0x040000CC, context.spriteScanline[204]);
        assertEquals(0x0400CC00, context.spriteScanline[205]);
        assertEquals(0x04CC0000, context.spriteScanline[206]);
        assertEquals(0x05808080, context.spriteScanline[207]);
    }

    @Test
    public void testSpritesYFlip() {
        // Arrange
        when(ppuRegisters.getPpuMask()).thenReturn(ppuMask);
        when(ppuMask.isSpriteRenderingEnabled()).thenReturn(true);
        when(ppuMask.isSpriteLeft8Shown()).thenReturn(true);
        SpriteAttributes sprite = new SpriteAttributes(95, 30, 0b1000_0011, 200, false);
        when(spriteSorter.getSprites(100)).thenReturn(new SpriteAttributes[]{sprite});
        when(renderHelper.getTileColorMapping(0, 30, 3))
                .thenReturn(new int[]{0, 1, 2, 3, 0, 1, 2, 3});

        // Act
        classUnderTest.initFrame();
        classUnderTest.renderScanline(context);

        // Assert
        assertEquals(0x05808080, context.spriteScanline[200]);
        assertEquals(0x04FF0000, context.spriteScanline[201]);
        assertEquals(0x0400FF00, context.spriteScanline[202]);
        assertEquals(0x040000FF, context.spriteScanline[203]);
        assertEquals(0x05808080, context.spriteScanline[204]);
        assertEquals(0x04FF0000, context.spriteScanline[205]);
        assertEquals(0x0400FF00, context.spriteScanline[206]);
        assertEquals(0x040000FF, context.spriteScanline[207]);
    }

    @Test
    public void testSpritesTruncated() {
        // Arrange
        when(ppuRegisters.getPpuMask()).thenReturn(ppuMask);
        when(ppuMask.isSpriteRenderingEnabled()).thenReturn(true);
        when(ppuMask.isSpriteLeft8Shown()).thenReturn(true);
        SpriteAttributes sprite = new SpriteAttributes(95, 30, 2, 253, false);
        when(spriteSorter.getSprites(100)).thenReturn(new SpriteAttributes[]{sprite});
        when(renderHelper.getTileColorMapping(0, 30, 4))
                .thenReturn(new int[]{0, 1, 2, 3, 0, 1, 2, 3});

        // Act
        classUnderTest.initFrame();
        classUnderTest.renderScanline(context);

        // Assert
        assertEquals(0x05808080, context.spriteScanline[253]);
        assertEquals(0x04CC0000, context.spriteScanline[254]);
        assertEquals(0x0400CC00, context.spriteScanline[255]);
    }

    @Test
    public void testSpritesOverlap() {
        // Arrange
        when(ppuRegisters.getPpuMask()).thenReturn(ppuMask);
        when(ppuMask.isSpriteRenderingEnabled()).thenReturn(true);
        when(ppuMask.isSpriteLeft8Shown()).thenReturn(true);
        SpriteAttributes sprite1 = new SpriteAttributes(95, 30, 0, 150, false);
        SpriteAttributes sprite2 = new SpriteAttributes(97, 50, 1, 152, false);
        when(spriteSorter.getSprites(100)).thenReturn(new SpriteAttributes[]{sprite2, sprite1});
        when(renderHelper.getTileColorMapping(0, 30, 4))
                .thenReturn(new int[]{0, 1, 0, 0, 2, 1, 2, 3});
        when(renderHelper.getTileColorMapping(0, 50, 2))
                .thenReturn(new int[]{0, 1, 2, 3, 0, 1, 2, 3});

        // Act
        classUnderTest.initFrame();
        classUnderTest.renderScanline(context);

        // Assert
        assertEquals(0x05808080, context.spriteScanline[150]);
        assertEquals(0x04440000, context.spriteScanline[151]);
        assertEquals(0x05808080, context.spriteScanline[152]);
        assertEquals(0x04880000, context.spriteScanline[153]);
        assertEquals(0x04004400, context.spriteScanline[154]);
        assertEquals(0x04440000, context.spriteScanline[155]);
        assertEquals(0x04004400, context.spriteScanline[156]);
        assertEquals(0x04000044, context.spriteScanline[157]);
        assertEquals(0x04008800, context.spriteScanline[158]);
        assertEquals(0x04000088, context.spriteScanline[159]);
    }

    @Test
    public void test8x16Sprites() {
        // Arrange
        when(ppuRegisters.getPpuMask()).thenReturn(ppuMask);
        when(ppuMask.isSpriteRenderingEnabled()).thenReturn(true);
        when(ppuMask.isSpriteLeft8Shown()).thenReturn(true);
        when(ppuCtrl.getSpriteSize()).thenReturn(1);
        SpriteAttributes sprite1 = new SpriteAttributes(95, 60, 0, 100, false);     // Tile 30, bank 0
        SpriteAttributes sprite2 = new SpriteAttributes(90, 161, 2, 200, false);    // Tile 80, bank 1
        when(spriteSorter.getSprites(100)).thenReturn(new SpriteAttributes[]{sprite2, sprite1});
        when(renderHelper.getTileColorMapping(0, 30, 4))
                .thenReturn(new int[]{0, 1, 2, 3, 0, 1, 2, 3});
        when(renderHelper.getTileColorMapping(1, 81, 1))
                .thenReturn(new int[]{3, 3, 2, 2, 1, 1, 0, 0});

        // Act
        classUnderTest.initFrame();
        classUnderTest.renderScanline(context);

        // Assert
        assertEquals(0x05808080, context.spriteScanline[100]);
        assertEquals(0x04440000, context.spriteScanline[101]);
        assertEquals(0x04004400, context.spriteScanline[102]);
        assertEquals(0x04000044, context.spriteScanline[103]);
        assertEquals(0x05808080, context.spriteScanline[104]);
        assertEquals(0x04440000, context.spriteScanline[105]);
        assertEquals(0x04004400, context.spriteScanline[106]);
        assertEquals(0x04000044, context.spriteScanline[107]);

        assertEquals(0x040000CC, context.spriteScanline[200]);
        assertEquals(0x040000CC, context.spriteScanline[201]);
        assertEquals(0x0400CC00, context.spriteScanline[202]);
        assertEquals(0x0400CC00, context.spriteScanline[203]);
        assertEquals(0x04CC0000, context.spriteScanline[204]);
        assertEquals(0x04CC0000, context.spriteScanline[205]);
        assertEquals(0x05808080, context.spriteScanline[206]);
        assertEquals(0x05808080, context.spriteScanline[207]);
    }

    @Test
    public void test8x16SpritesYFlip() {
        // Arrange
        when(ppuRegisters.getPpuMask()).thenReturn(ppuMask);
        when(ppuMask.isSpriteRenderingEnabled()).thenReturn(true);
        when(ppuMask.isSpriteLeft8Shown()).thenReturn(true);
        when(ppuCtrl.getSpriteSize()).thenReturn(1);
        SpriteAttributes sprite1 = new SpriteAttributes(95, 60, 0b1000_0000, 100, false);     // Tile 30, bank 0
        SpriteAttributes sprite2 = new SpriteAttributes(90, 161, 0b1000_0010, 200, false);    // Tile 80, bank 1
        when(spriteSorter.getSprites(100)).thenReturn(new SpriteAttributes[]{sprite2, sprite1});
        when(renderHelper.getTileColorMapping(0, 31, 3))
                .thenReturn(new int[]{0, 1, 2, 3, 0, 1, 2, 3});
        when(renderHelper.getTileColorMapping(1, 80, 6))
                .thenReturn(new int[]{3, 3, 2, 2, 1, 1, 0, 0});

        // Act
        classUnderTest.initFrame();
        classUnderTest.renderScanline(context);

        // Assert
        assertEquals(0x05808080, context.spriteScanline[100]);
        assertEquals(0x04440000, context.spriteScanline[101]);
        assertEquals(0x04004400, context.spriteScanline[102]);
        assertEquals(0x04000044, context.spriteScanline[103]);
        assertEquals(0x05808080, context.spriteScanline[104]);
        assertEquals(0x04440000, context.spriteScanline[105]);
        assertEquals(0x04004400, context.spriteScanline[106]);
        assertEquals(0x04000044, context.spriteScanline[107]);

        assertEquals(0x040000CC, context.spriteScanline[200]);
        assertEquals(0x040000CC, context.spriteScanline[201]);
        assertEquals(0x0400CC00, context.spriteScanline[202]);
        assertEquals(0x0400CC00, context.spriteScanline[203]);
        assertEquals(0x04CC0000, context.spriteScanline[204]);
        assertEquals(0x04CC0000, context.spriteScanline[205]);
        assertEquals(0x05808080, context.spriteScanline[206]);
        assertEquals(0x05808080, context.spriteScanline[207]);
    }
}
