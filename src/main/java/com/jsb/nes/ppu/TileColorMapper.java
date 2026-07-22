package com.jsb.nes.ppu;

import static com.jsb.nes.ppu.PpuConstants.TILE_WIDTH;

/**
 * The NES tile renderer takes two bytes at a time, treating one as the high plane and the other
 * as the low plane.  The two bytes thusly define eight two-bit values, which are used as indices
 * into the palettes to determine the eight pixel colors that make up a row of a tile.  We compute
 * those and return it as an array of eight ints, each a value from 0-3.
 * <br>
 * Instead of computing the array each time, we can calculate all possibilities and index into
 * an array to get our result.  At 256*256 entries, with an eight-byte array as the result,
 * that's a megabyte plus overhead.  Back in the day, it would be considered a huge waste of
 * memory.  Today?  Meh.
 */
public class TileColorMapper {

    private static final int LOW_PLANE_MASK = 0b0000_0001;
    private static final int HIGH_PLANE_MASK = 0b0000_0010;

    // Map is int[high][low][8]
    private static final int[][][] map = new int[256][][];
    
    static {
        for (int lowPlane = 0; lowPlane < 256; lowPlane++) {
            map[lowPlane] = new int[256][];
            for (int highPlane = 0; highPlane < 256; highPlane++) {
                // Temp copies
                int lowBits = lowPlane;
                int highBits = highPlane << 1;
                int[] result = new int[TILE_WIDTH];
                for (int i = TILE_WIDTH - 1; i >= 0; i--) {     // More significant bits are further left
                    result[i] = (highBits & HIGH_PLANE_MASK) | (lowBits & LOW_PLANE_MASK);
                    highBits >>= 1;
                    lowBits >>= 1;
                }
                map[lowPlane][highPlane] = result;
            }
        }
    }
    
    public static int[] tileColorMapping(int lowPlane, int highPlane) {
        return map[lowPlane][highPlane];
    }
}
