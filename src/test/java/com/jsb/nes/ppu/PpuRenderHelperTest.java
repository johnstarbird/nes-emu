package com.jsb.nes.ppu;

import com.jsb.nes.ppu.register.PpuMask;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PpuRenderHelperTest {

    private static final int[][] EXPECTED_BACKGROUND_PALETTE = {
            {0x01626249, 0x00902000, 0x00a00b1b, 0x00900035},
            {0x01626249, 0x0024004f, 0x00001148, 0x00002735},
            {0x01626249, 0x00004a00, 0x00004f00, 0x00244700},
            {0x01626249, 0x00000000, 0x00000000, 0x00000000}

    };
    private static final int[][] EXPECTED_SPRITE_PALETTE = {
            {0x01626249, 0x00e15617, 0x00ff3939, 0x00ef235e},
            {0x01626249, 0x00642287, 0x000e3781, 0x00005569},
            {0x01626249, 0x00008821, 0x00009005, 0x00478900},
            {0x01626249, 0x00000000, 0x00000000, 0x00000000}
    };

    @Mock
    PpuRegisters ppuRegisters;
    @Mock
    PpuMask ppuMask;
    @Mock
    PpuMemory ppuMemory;

    @InjectMocks
    PpuRenderHelper classUnderTest;

    @Test
    public void testLoadPalettes() {
        // Arrange
        when(ppuRegisters.getPpuMask()).thenReturn(ppuMask);
        when(ppuMask.isGrayscale()).thenReturn(false);
        when(ppuMask.getColorEmphasis()).thenReturn(0b011);
        when(ppuMemory.read(anyInt())).thenAnswer(invocationOnMock -> {
            int address = invocationOnMock.getArgument(0);
            if (address < 0x3F00 || address > 0x3FFF) {
                fail("Attempt to read %#X from palette memory out of range".formatted(address));
            }
            return address & 0x001F;    // Master palette index equal to low five bits of address
        });
        PpuContext context = new PpuContext();

        // Act
        classUnderTest.loadPalettes(context);

        // Assert
        int[][] palette = context.backgroundPalette;
        for (int i = 0; i < 4; i++) {
            assertArrayEquals(palette[i], EXPECTED_BACKGROUND_PALETTE[i], "Background arrays differ in row " + i);
        }

        palette = context.spritePalette;
        for (int i = 0; i < 4; i++) {
            assertArrayEquals(palette[i], EXPECTED_SPRITE_PALETTE[i], "Sprite arrays differ in row " + i);
        }
    }

    @Test
    public void testGetTileColorMapping() {
        // Arrange
        final int address = 16 * 5 + 4;     // Table 0, tile 5, line 4;
        when(ppuMemory.read(address)).thenReturn(0b0101_1010);
        when(ppuMemory.read(address + 8)).thenReturn(0b0011_1100);
        final int[] expectedResult = new int[]{0b00, 0b01, 0b10, 0b11, 0b11, 0b10, 0b01, 0b00};

        // Act
        int[] result = classUnderTest.getTileColorMapping(0, 5, 4);

        // Assert
        assertArrayEquals(expectedResult, result);
    }

}
