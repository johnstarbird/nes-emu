package com.jsb.nes.ppu;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PpuBackgroundRenderHelperTest {

    @Mock
    PpuMemory ppuMemory;

    @InjectMocks
    PpuBackgroundRenderHelper classUnderTest;

    @Test
    public void testLoadNametableRow() {
        // Arrange
        final int[] nametableAddresses = new int[]{
                0x2636, 0x2637, 0x2638, 0x2639, 0x263A, 0x263B, 0x263C, 0x263D,
                0x263E, 0x263F, 0x2A20, 0x2A21, 0x2A22, 0x2A23, 0x2A24, 0x2A25,
                0x2A26, 0x2A27, 0x2A28, 0x2A29, 0x2A2A, 0x2A2B, 0x2A2C, 0x2A2D,
                0x2A2E, 0x2A2F, 0x2A30, 0x2A31, 0x2A32, 0x2A33, 0x2A34, 0x2A35, 0x2A36
        };
        final int[] tiles = new int[]{
                4, 45, 2, 0, 21, 22, 21, 22, 41, 2, 33, 18, 13, 8, 33, 21,
                1, 33, 33, 33, 33, 12, 0, 0, 0, 0, 0, 22, 15, 37, 31, 20, 11
        };
        final int[] attributeAddresses = new int[]{
                0x27E5, 0x27E6, 0x27E7,
                0x2BE0, 0x2BE1, 0x2BE2, 0x2BE3, 0x2BE4, 0x2BE5
        };
        final int[] attributes = new int[]{     // Top row of metablocks; row = 17 = 1 mod 4
                0b0000_0110, 0b1111_0001, 0b0000_1111,
                0b1111_0000, 0b0000_1011, 0b1111_1010, 0b0000_1011, 0b1111_0110, 0b0000_1100
        };
        final int[] expectedPaletteIds = new int[]{
                0b01, 0b01, 0b01, 0b01, 0b00, 0b00, 0b11, 0b11,
                0b11, 0b11, 0b00, 0b00, 0b00, 0b00, 0b11, 0b11,
                0b10, 0b10, 0b10, 0b10, 0b10, 0b10, 0b11, 0b11,
                0b10, 0b10, 0b10, 0b10, 0b01, 0b01, 0b00, 0b00, 0b11

        };

        for (int i = 0; i < 33; i++) {
            when(ppuMemory.read(nametableAddresses[i])).thenReturn(tiles[i]);
        }
        for (int i = 0; i < 9; i++) {
            when(ppuMemory.read(attributeAddresses[i])).thenReturn(attributes[i]);
        }

        PpuContext context = new PpuContext();

        // Act
        classUnderTest.loadTileInfoForRow(context, 0x2636);

        // Assert
        assertArrayEquals(tiles, context.backgroundTileIds);
        assertArrayEquals(expectedPaletteIds, context.backgroundPaletteIds);
    }

    @Test
    public void testLoadNametableRowWrapToNametable0() {
        // Arrange
        final int[] nametableAddresses = new int[]{
                0x2E36, 0x2E37, 0x2E38, 0x2E39, 0x2E3A, 0x2E3B, 0x2E3C, 0x2E3D, 0x2E3E, 0x2E3F, 0x2220, 0x2221,
                0x2222, 0x2223, 0x2224, 0x2225, 0x2226, 0x2227, 0x2228, 0x2229, 0x222A, 0x222B, 0x222C, 0x222D,
                0x222E, 0x222F, 0x2230, 0x2231, 0x2232, 0x2233, 0x2234, 0x2235, 0x2236
        };
        final int[] tiles = new int[]{
                4, 45, 2, 0, 21, 22, 21, 22, 41, 2, 33, 18, 13, 8, 33, 21,
                1, 33, 33, 33, 33, 12, 0, 0, 0, 0, 0, 22, 15, 37, 31, 20, 11
        };
        final int[] attributeAddresses = new int[]{
                0x2FE5, 0x2FE6, 0x2FE7,
                0x23E0, 0x23E1, 0x23E2, 0x23E3, 0x23E4, 0x23E5
        };
        final int[] attributes = new int[]{     // Top row of metablocks; row = 17 = 1 mod 4
                0b0000_0110, 0b1111_0001, 0b0000_1111,
                0b1111_0000, 0b0000_1011, 0b1111_1010, 0b0000_1011, 0b1111_0110, 0b0000_1100
        };
        final int[] expectedPaletteIds = new int[]{
                0b01, 0b01, 0b01, 0b01, 0b00, 0b00, 0b11, 0b11,
                0b11, 0b11, 0b00, 0b00, 0b00, 0b00, 0b11, 0b11,
                0b10, 0b10, 0b10, 0b10, 0b10, 0b10, 0b11, 0b11,
                0b10, 0b10, 0b10, 0b10, 0b01, 0b01, 0b00, 0b00, 0b11

        };

        for (int i = 0; i < 33; i++) {
            when(ppuMemory.read(nametableAddresses[i])).thenReturn(tiles[i]);
        }
        for (int i = 0; i < 9; i++) {
            when(ppuMemory.read(attributeAddresses[i])).thenReturn(attributes[i]);
        }

        PpuContext context = new PpuContext();

        // Act
        classUnderTest.loadTileInfoForRow(context, 0x2E36);

        // Assert
        assertArrayEquals(tiles, context.backgroundTileIds);
        assertArrayEquals(expectedPaletteIds, context.backgroundPaletteIds);
    }

    @Test
    public void testNametableIdConversion() {
        assertEquals(0, classUnderTest.nameTableIdFromAddress(0x2051));
        assertEquals(1, classUnderTest.nameTableIdFromAddress(0x2678));
        assertEquals(2, classUnderTest.nameTableIdFromAddress(0x2933));
        assertEquals(3, classUnderTest.nameTableIdFromAddress(0x2E41));

        assertEquals(0x2214, classUnderTest.addNameTableIdToAddress(0x2214, 0));
        assertEquals(0x25A3, classUnderTest.addNameTableIdToAddress(0x21A3, 1));
        assertEquals(0x2A2A, classUnderTest.addNameTableIdToAddress(0x222A, 2));
        assertEquals(0x2C30, classUnderTest.addNameTableIdToAddress(0x2030, 3));
    }
}
