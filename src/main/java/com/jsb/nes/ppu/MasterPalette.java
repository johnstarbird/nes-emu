package com.jsb.nes.ppu;

import static com.jsb.nes.common.ByteUtil.BYTE_MASK;

/**
 * The NES master palette has 64 colors, but the top three bits of PPUMASK allow you to emphasize
 * a color component when drawn onscreen.  The way we approximate it is that if any color emphasis
 * is set, darken the components that aren't emphasized by 25%.
 * <br>
 * Rather than do it on the fly, we can pre-compute all the color emphases and put them into an
 * array.  The array index may feel a bit backward from what you'd expect, because the bits in
 * PPUMASK are blue-green-red, highest to lowest.
 * <br>
 * In addition, a bit in PPUMASK indicates that pixels are to be drawn in grayscale.  Be aware
 * that emphasizing a grayscale pixel has the same effect, so it will come out with a colored
 * tint to it.
 */
public class MasterPalette {
    private static final double DARKEN_FACTOR = 0.75;
    private static final int PALETTE_SIZE = 64;
    private static final int[] BASE_PALETTE = {
            0x00626262, 0x00902001, 0x00a00b24, 0x00900047, 0x00620060, 0x0024006a, 0x00001160, 0x00002747,
            0x00003c24, 0x00004a01, 0x00004f00, 0x00244700, 0x00623600, 0x00000000, 0x00000000, 0x00000000,
            0x00ababab, 0x00e1561f, 0x00ff394d, 0x00ef237e, 0x00b71ba3, 0x006422b4, 0x000e37ac, 0x0000558c,
            0x0000725e, 0x0000882d, 0x00009007, 0x00478900, 0x009d7300, 0x00000000, 0x00000000, 0x00000000,
            0x00ffffff, 0x00ffac67, 0x00ff8d95, 0x00ff75c8, 0x00ff6af2, 0x00c56fff, 0x006a83ff, 0x001fa0e6,
            0x0000bfb8, 0x0001d885, 0x0035e35b, 0x0088de45, 0x00e3ca49, 0x004e4e4e, 0x00000000, 0x00000000,
            0x00ffffff, 0x00ffe0bf, 0x00ffd3d1, 0x00ffc9e6, 0x00ffc3f7, 0x00eec4ff, 0x00c9cbff, 0x00a9d7f7,
            0x0097e3e6, 0x0097eed1, 0x00a9f3bf, 0x00c9f2b5, 0x00eeebb5, 0x00b8b8b8, 0x00000000, 0x00000000
    };

    public static final int[][] MASTER_PALETTE = new int[8][];
    public static final int[][] GRAYSCALE_PALETTE = new int[8][];

    static {
        // Create all the palette arrays
        for (int i = 0; i < 8; i++) {
            MASTER_PALETTE[i] = new int[PALETTE_SIZE];
            GRAYSCALE_PALETTE[i] = new int[PALETTE_SIZE];
        }

        // Loop over all the colors in the base palette
        for (int i = 0; i < PALETTE_SIZE; i++) {
            int red = BASE_PALETTE[i] >> 16 & BYTE_MASK;
            int green = BASE_PALETTE[i] >> 8 & BYTE_MASK;
            int blue = BASE_PALETTE[i] & BYTE_MASK;
            int avg = (red + green + blue) / 3;
            
            MASTER_PALETTE[0][i] = buildColor(red, green, blue);
            MASTER_PALETTE[1][i] = emphasize(red, green, blue, true, false, false);
            MASTER_PALETTE[2][i] = emphasize(red, green, blue, false, true, false);
            MASTER_PALETTE[3][i] = emphasize(red, green, blue, true, true, false);
            MASTER_PALETTE[4][i] = emphasize(red, green, blue, false, false, true);
            MASTER_PALETTE[5][i] = emphasize(red, green, blue, true, false, true);
            MASTER_PALETTE[6][i] = emphasize(red, green, blue, false, true, true);
            MASTER_PALETTE[7][i] = emphasize(red, green, blue, true, true, true);

            GRAYSCALE_PALETTE[0][i] = buildColor(avg, avg, avg);
            GRAYSCALE_PALETTE[1][i] = emphasize(avg, avg, avg, true, false, false);
            GRAYSCALE_PALETTE[2][i] = emphasize(avg, avg, avg, false, true, false);
            GRAYSCALE_PALETTE[3][i] = emphasize(avg, avg, avg, true, true, false);
            GRAYSCALE_PALETTE[4][i] = emphasize(avg, avg, avg, false, false, true);
            GRAYSCALE_PALETTE[5][i] = emphasize(avg, avg, avg, true, false, true);
            GRAYSCALE_PALETTE[6][i] = emphasize(avg, avg, avg, false, true, true);
            GRAYSCALE_PALETTE[7][i] = emphasize(avg, avg, avg, true, true, true);

        }
    }

    private static int emphasize(int red, int green, int blue,
                                 boolean emphasizeRed, boolean emphasizeGreen, boolean emphasizeBlue) {

        boolean allBitsSet = emphasizeRed && emphasizeGreen && emphasizeBlue;

        if (allBitsSet || !emphasizeRed) {
            red = (int) (red * DARKEN_FACTOR);
        }
        if (allBitsSet || !emphasizeGreen) {
            green = (int) (green * DARKEN_FACTOR);
        }
        if (allBitsSet || !emphasizeBlue) {
            blue = (int) (blue * DARKEN_FACTOR);
        }
        
        return buildColor(red, green, blue);
    }
    
    private static int buildColor(int red, int green, int blue) {
        return (red << 16) | (green << 8) | blue;
    }
}
