package com.jsb.nes.ppu;

public class PpuConstants {
    // Dimensions of visible screen
    public static final int VISIBLE_SCREEN_WIDTH = 256;
    public static final int VISIBLE_SCREEN_HEIGHT = 240;
    public static final int FIRST_VISIBLE_SCANLINE = 0;
    public static final int LAST_VISIBLE_SCANLINE = 239;
    public static final int POST_RENDER_SCANLINE = 240;
    public static final int PRE_RENDER_SCANLINE = 261;

    // Dimensions of dots spent drawing screen, both visible and off-screen.
    public static final int FULL_SCREEN_WIDTH = 341;
    public static final int FULL_SCREEN_HEIGHT = 262;

    // Times when certain events happen.
    public static final int DRAW_SCANLINE_DOT = 1;
    public static final int VBLANK_DOT = frameDot((POST_RENDER_SCANLINE + 1), 1);
    public static final int PPUSTATUS_FLAGS_RESET_DOT = frameDot(PRE_RENDER_SCANLINE, 1);
    public static final int LAST_DOT = frameDot(PRE_RENDER_SCANLINE, FULL_SCREEN_WIDTH) - 1;
    public static final int INCREMENT_Y_DOT = 256;
    public static final int COPY_HOR_T_TO_V_DOT = 257;    // When to copy horizontal t to v
    public static final int COPY_VERT_T_TO_V_DOT = frameDot(PRE_RENDER_SCANLINE, 304);

    // Palette details
    public static final int NUM_PALETTES = 4;   // Each, for background and sprites
    public static final int PALETTE_SIZE = 4;

    // ARGB settings for individual pixels.  The background and sprite renderers can use these
    // flags in the alpha channel while generating the output, then the alpha value can be
    // rewritten to 0xFF when displaying.
    public static final int BACKDROP_FLAG = 0x01000000; // Indicates a palette color on a pixel is the backdrop color.
    public static final int PRIORITY_FLAG = 0x02000000; // Sprite pixel priority: if set, sprite is behind background.
    public static final int SPRITE_FLAG = 0x04000000;   // Indicates that a sprite has written this pixel
    public static final int SPRITE0_FLAG = 0x08000000;  // Indicates that sprite0 has written this pixel
    public static final int FULL_ALPHA = 0xFF000000;    // Max value for alpha component

    // Tile (pattern) details
    public static final int PPU_PATTERN_TABLE_START = 0x0000;
    public static final int PPU_PATTERN_TABLE_SIZE = 0x1000;
    public static final int PPU_PATTERN_TABLE_2_START = PPU_PATTERN_TABLE_START + PPU_PATTERN_TABLE_SIZE;
    public static final int TILE_HEIGHT = 8;    // Number of lines in a tile
    public static final int TILE_WIDTH = 8;     // Bits in a byte
    public static final int TILE_BYTES = TILE_HEIGHT * 2;    // Total number of bytes in the tile; uses two planes
    public static final int SCREEN_WIDTH_IN_TILES = VISIBLE_SCREEN_WIDTH / TILE_WIDTH;

    // Nametable details
    public static final int NAMETABLES_START = 0x2000;
    public static final int NAMETABLE_SIZE = 0x0400;

    // Attribute table
    public static final int ATTRIBUTE_TABLE_OFFSET = 960;   // Offset of attribute table from start of nametable

    // Sprite details
    public static final int NUM_SPRITES = 64;
    public static final int MAX_SPRITES_PER_SCANLINE = 8;
    public static final int SPRITE_8x8_HEIGHT = 8;  // Yeah, whatever.  Constant of the year.
    public static final int SPRITE_8x16_HEIGHT = 16;

    /**
     * Convenience function to compute the dot within the frame given the scanline and the dot
     * within the scanline
     * @param scanline Scanline that dot is on
     * @param scanlineDot Dot within the scanline
     * @return Dot number within the frame
     */
    public static int frameDot(int scanline, int scanlineDot) {
        return scanline * FULL_SCREEN_WIDTH + scanlineDot;
    }
}
