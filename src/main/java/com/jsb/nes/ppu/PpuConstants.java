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

    // Times when certain events happen.  If the constant name contains "FR_DOT", the dot refers to
    // the dot within the frame.  If it's "SC_DOT", that means the dot within the scanline.
    public static final int VBLANK_FR_DOT = frameDot((POST_RENDER_SCANLINE + 1), 1);    // When we signal VBlank
    public static final int FLAG_RESET_FR_DOT = frameDot(PRE_RENDER_SCANLINE, 1);    // When to clear VBlank, sprite 0, and overflow
    public static final int FRAME_END_DOT = frameDot(PRE_RENDER_SCANLINE, FULL_SCREEN_WIDTH);
    public static final int COPY_HOR_T_SC_DOT = 257;    // When to copy horizontal t to v

    // Palette details
    public static final int BACKDROP_FLAG = 0x01000000; // Indicates a palette color is the backdrop color.
    public static final int FULL_ALPHA = 0xFF000000;    // Max value for alpha component
    public static final int NUM_PALETTES = 4;   // Each, for background and sprites
    public static final int PALETTE_SIZE = 4;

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

    // Attribute table
    public static final int ATTRIBUTE_TABLE_OFFSET = 960;   // Offset of attribute table from start of nametable

    private static int frameDot(int scanline, int scanlineDot) {
        return scanline * FULL_SCREEN_WIDTH + scanlineDot;
    }
}
