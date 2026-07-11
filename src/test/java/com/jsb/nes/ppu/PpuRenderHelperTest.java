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
            {0x01626249, 0x0001206C, 0x00240B78, 0x0047006C},
            {0x01626249, 0x006A001B, 0x00601100, 0x00472700},
            {0x01626249, 0x00014A00, 0x00004F00, 0x0000471B},
            {0x01626249, 0x00000000, 0x00000000, 0x00000000}

    };
    private static final int[][] EXPECTED_SPRITE_PALETTE = {
            {0x01626249, 0x001F56A8, 0x004D39BF, 0x007E23B3},
            {0x01626249, 0x00B4224B, 0x00AC370A, 0x008C5500},
            {0x01626249, 0x002D8800, 0x00079000, 0x00008935},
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
            assertArrayEquals(EXPECTED_BACKGROUND_PALETTE[i], palette[i], "Background arrays differ in row " + i);
        }

        palette = context.spritePalette;
        for (int i = 0; i < 4; i++) {
            assertArrayEquals(EXPECTED_SPRITE_PALETTE[i], palette[i], "Sprite arrays differ in row " + i);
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
