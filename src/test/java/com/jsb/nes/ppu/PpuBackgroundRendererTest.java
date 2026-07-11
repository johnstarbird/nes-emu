package com.jsb.nes.ppu;

import com.jsb.nes.ppu.register.PpuCtrl;
import com.jsb.nes.ppu.register.PpuMask;
import com.jsb.nes.ppu.register.internal.Loopy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PpuBackgroundRendererTest {

    @Mock
    private PpuRegisters ppuRegisters;
    @Mock
    private PpuBackgroundRenderHelper backgroundRenderHelper;
    @Mock
    private PpuRenderHelper renderHelper;
    @Mock
    private Loopy loopyRegister;
    @Mock
    private PpuMask ppuMask;
    @Mock
    private PpuCtrl ppuCtrl;

    private PpuContext context;
    private int[][] palette = new int[][]{
            {10, 20, 30, 40},
            {11, 21, 31, 41},
            {12, 22, 32, 42},
            {13, 23, 33, 43}
    };
    private int[] backgroundPattern = new int[]{
            10, 20, 30, 40, 40, 30, 20, 10,
            11, 21, 31, 41, 41, 31, 21, 11,
            12, 22, 32, 42, 42, 32, 22, 12,
            13, 23, 33, 43, 43, 33, 23, 13
    };

    @InjectMocks
    private PpuBackgroundRenderer classUnderTest;

    @BeforeEach
    public void setup() {
        context = new PpuContext();
        context.currentScanline = 60;
        context.backgroundPalette = palette;
        context.backgroundScanline = new int[256];
        Arrays.fill(context.backgroundScanline, 99);
        context.backgroundPaletteIds = new int[33];
        for (int i = 0; i < 33; i++) {
            context.backgroundPaletteIds[i] = i % 4;
        }
    }

    @Test
    public void testBasicRender() {
        // Arrange
        when(ppuRegisters.getPpuMask()).thenReturn(ppuMask);
        when(ppuMask.isBackgroundRenderingEnabled()).thenReturn(true);
        when(ppuMask.isBackgroundLeft8Shown()).thenReturn(true);
        when(ppuRegisters.getPpuCtrl()).thenReturn(ppuCtrl);
        when(ppuCtrl.getBackgroundPatternTableId()).thenReturn(0);
        when(loopyRegister.getFineY()).thenReturn(0);
        when(loopyRegister.getFineX()).thenReturn(6);
        
        int[] pixelPattern = new int[]{0, 1, 2, 3, 3, 2, 1, 0};
        when(renderHelper.getTileColorMapping(anyInt(), anyInt(), anyInt())).thenReturn(pixelPattern);

        // Act
        classUnderTest.renderScanline(context);

        // Assert
        verify(backgroundRenderHelper).loadTileInfoForRow(context);
        for (int i = 0; i < 256; i++) {
            assertEquals(backgroundPattern[(i + 6) % 32], context.backgroundScanline[i]);
        }
    }

    @Test
    public void testRenderNoTileLoad() {
        // Arrange
        when(ppuRegisters.getPpuMask()).thenReturn(ppuMask);
        when(ppuMask.isBackgroundRenderingEnabled()).thenReturn(true);
        when(ppuMask.isBackgroundLeft8Shown()).thenReturn(true);
        when(ppuRegisters.getPpuCtrl()).thenReturn(ppuCtrl);
        when(ppuCtrl.getBackgroundPatternTableId()).thenReturn(0);
        when(loopyRegister.getFineY()).thenReturn(3);
        when(loopyRegister.getFineX()).thenReturn(6);

        int[] pixelPattern = new int[]{0, 1, 2, 3, 3, 2, 1, 0};
        when(renderHelper.getTileColorMapping(anyInt(), anyInt(), anyInt())).thenReturn(pixelPattern);

        // Act
        classUnderTest.renderScanline(context);

        // Assert
        verify(backgroundRenderHelper, never()).loadTileInfoForRow(context);
        for (int i = 0; i < 256; i++) {
            assertEquals(backgroundPattern[(i + 6) % 32], context.backgroundScanline[i]);
        }
    }

    @Test
    public void testRenderDisabled() {
        // Arrange
        when(ppuRegisters.getPpuMask()).thenReturn(ppuMask);
        when(ppuMask.isBackgroundRenderingEnabled()).thenReturn(false);

        // Act
        classUnderTest.renderScanline(context);

        // Assert
        verifyNoInteractions(renderHelper, backgroundRenderHelper, loopyRegister);
        for (int i = 0; i < 256; i++) {
            assertEquals(10, context.backgroundScanline[i]);
        }
    }

    @Test
    public void testRenderLeft8Disabled() {
        // Arrange
        when(ppuRegisters.getPpuMask()).thenReturn(ppuMask);
        when(ppuMask.isBackgroundRenderingEnabled()).thenReturn(true);
        when(ppuMask.isBackgroundLeft8Shown()).thenReturn(false);
        when(ppuRegisters.getPpuCtrl()).thenReturn(ppuCtrl);
        when(ppuCtrl.getBackgroundPatternTableId()).thenReturn(0);
        when(loopyRegister.getFineY()).thenReturn(0);
        when(loopyRegister.getFineX()).thenReturn(6);

        int[] pixelPattern = new int[]{0, 1, 2, 3, 3, 2, 1, 0};
        when(renderHelper.getTileColorMapping(anyInt(), anyInt(), anyInt())).thenReturn(pixelPattern);

        // Act
        classUnderTest.renderScanline(context);

        // Assert
        verify(backgroundRenderHelper).loadTileInfoForRow(context);
        for (int i = 0; i < 8; i++) {
            assertEquals(10, context.backgroundScanline[i]);
        }
        for (int i = 8; i < 256; i++) {
            assertEquals(backgroundPattern[(i + 6) % 32], context.backgroundScanline[i]);
        }
    }
}
