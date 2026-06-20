package com.jsb.nes.ppu;

import com.jsb.nes.hardware.video.Display;

import static com.jsb.nes.ppu.PpuConstants.SCREEN_WIDTH_IN_TILES;
import static com.jsb.nes.ppu.PpuConstants.VISIBLE_SCREEN_WIDTH;

public class PpuContext {

    public Display display;    // Display for writing current frame

    public int currentFrame;        // Frame number
    public int currentScanline;     // From 0 to 239 visible, 240 to 261 at VBlank
    public int currentScanlineDot;  // Unit of timing on a scanline, 0 to 255 visible, 256 to 340 on HBlank
    public int currentFrameDot;     // Current dot as measured over entire frame.
    public int currentNameTableId;  // ID of nametable that rendering starts in

    // Scroll info
    public int fineScrollX;
    public int fineScrollY;
    public int scanlineStartAddress;

    // Background info
    public int[][] backgroundPalette;
    public int[] backgroundTileIds = new int[SCREEN_WIDTH_IN_TILES + 1];   // Tile id of each tile in the current scanline
    public int[] backgroundPaletteIds = new int[SCREEN_WIDTH_IN_TILES + 1];  // Palette id to use (0-3) for each tile in the current scanline

    // Sprite info
    public int[][] spritePalette;

    // Workspaces for current scanline
    public int[] backgroundScanline = new int[VISIBLE_SCREEN_WIDTH];
    public int[] spriteScanline = new int[VISIBLE_SCREEN_WIDTH];
    public int[] scanlineOutput = new int[VISIBLE_SCREEN_WIDTH];
}
