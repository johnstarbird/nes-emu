package com.jsb.nes.ppu;

import com.jsb.nes.ppu.register.internal.Loopy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PpuBackgroundRenderHelperTest {

    @Mock
    private PpuMemory ppuMemory;

    @Mock
    private Loopy loopyRegister;

    @InjectMocks
    private PpuBackgroundRenderHelper classUnderTest;

    @Test
    public void testLoadNametableRow() {
        // Arrange
        final int[] nametableAddresses = new int[]{
                0x2236, 0x2237, 0x2238, 0x2239, 0x223A, 0x223B, 0x223C, 0x223D,
                0x223E, 0x223F, 0x2620, 0x2621, 0x2622, 0x2623, 0x2624, 0x2625,
                0x2626, 0x2627, 0x2628, 0x2629, 0x262A, 0x262B, 0x262C, 0x262D,
                0x262E, 0x262F, 0x2630, 0x2631, 0x2632, 0x2633, 0x2634, 0x2A35, 0x2636
        };
        final int[] tiles = new int[]{
                4, 45, 2, 0, 21, 22, 21, 22, 41, 2, 33, 18, 13, 8, 33, 21,
                1, 33, 33, 33, 33, 12, 0, 0, 0, 0, 0, 22, 15, 37, 31, 20, 11
        };
        final int[] attributeAddresses = new int[]{
                0x23E5, 0x23E6, 0x23E7,
                0x27E0, 0x27E1, 0x27E2, 0x27E3, 0x27E4, 0x27E5
        };
        final int[] attributes = new int[]{     // Top row of metablocks; tile row = 17 = 1 mod 4
                0b0000_0110, 0b1111_0001, 0b0000_1111,
                0b1111_0000, 0b0000_1011, 0b1111_1010, 0b0000_1011, 0b1111_0110, 0b0000_1100
        };
        final int[] expectedPaletteIds = new int[]{
                0b01, 0b01, 0b01, 0b01, 0b00, 0b00, 0b11, 0b11,
                0b11, 0b11, 0b00, 0b00, 0b00, 0b00, 0b11, 0b11,
                0b10, 0b10, 0b10, 0b10, 0b10, 0b10, 0b11, 0b11,
                0b10, 0b10, 0b10, 0b10, 0b01, 0b01, 0b00, 0b00, 0b11

        };

        // This gets a bit ugly with the loopy registers.  Since the getters take no parameters,
        // you have to mock them as a repeated return.  The easiest way is with answers.  Just keep
        // track of the indexes (externally) to know what value to return.
        final int[] indexes = new int[]{0, 0, 0};
        when(loopyRegister.getVAsAddressOffset()).thenAnswer(
                (Answer<Integer>) invocationOnMock -> nametableAddresses[indexes[0]++] & 0x0FFF);
        when(loopyRegister.getCoarseX()).thenAnswer(
                (Answer<Integer>) invocationOnMock -> nametableAddresses[indexes[1]++] & 0x001F);
        when(loopyRegister.getNametable()).thenAnswer(
                (Answer<Integer>) invocationOnMock -> indexes[2]++ < 10 ? 0b00 : 0b01);
        when(loopyRegister.getCoarseY()).thenReturn(0b10001);

        for (int i = 0; i < 33; i++) {
            when(ppuMemory.read(nametableAddresses[i])).thenReturn(tiles[i]);
        }

        for (int i = 0; i < 9; i++) {
            when(ppuMemory.read(attributeAddresses[i])).thenReturn(attributes[i]);
        }

        PpuContext context = new PpuContext();

        // Act
        classUnderTest.loadTileInfoForRow(context);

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
