package com.jsb.nes.ppu;

import jakarta.inject.Inject;

import static com.jsb.nes.ppu.PpuConstants.ATTRIBUTE_TABLE_OFFSET;
import static com.jsb.nes.ppu.PpuConstants.NAMETABLES_START;
import static com.jsb.nes.ppu.PpuConstants.SCREEN_WIDTH_IN_TILES;
import static com.jsb.nes.ppu.PpuConstants.TILE_HEIGHT;

public class PpuBackgroundRenderHelper {
    private static int instanceCount = 0;

    private static final int TILE_OFFSET_MASK = 0x03FF;     // To mask the relative offset in the nametable from the address
    private static final int ADDRESS_NAMETABLE_MASK = 0x0C00;   // To mask off the nametable id from the address
    private static final int ADDRESS_NAMETABLE_SHIFT = 10;      // Number of bits to shift to get the nametable id

    public final PpuMemory ppuMemory;

    @Inject
    public PpuBackgroundRenderHelper(PpuMemory ppuMemory) {
        System.out.printf("Creating instance %d of %s%n", ++instanceCount, getClass().getSimpleName());
        this.ppuMemory = ppuMemory;
    }

    /**
     * Load the current row from the nametable into the context.  Unless some kind of split scroll
     * happens during HBlank, we can use this row for the next eight scanlines.  Also load the palette
     * ids in their own array corresponding to the tiles.  Since the palette of a block applies to
     * pairs of tiles in a row, the array will (mostly) have every two entries with the same value.
     * <br>
     * Since the row is likely to span two nametables, we'll break the load into two batches, one
     * from each nametable.
     *
     * @param context      The PPU rendering context
     * @param startAddress Starting tile address within the visible row
     */
    public void loadTileInfoForRow(PpuContext context, int startAddress) {
        // Load enough tile info into tile row to span the screen, plus one.  If the first
        // tile is partially scrolled, we'll need one more at the end to cover the difference.
        //
        // Start by figuring out how many tiles we can fit in before wrapping to the next nametable.
        int firstBatchSize = SCREEN_WIDTH_IN_TILES - (startAddress % SCREEN_WIDTH_IN_TILES);
        int secondBatchSize = SCREEN_WIDTH_IN_TILES - firstBatchSize + 1;

        // Do the first batch of tiles from the given nametable
        int nameTableId = nameTableIdFromAddress(startAddress);
        loadTileInfoForRange(context, startAddress, 0, firstBatchSize);

        // Scroll to the next nametable, reset to the same row, and continue
        nameTableId = (nameTableId + 1) & 0b11;
        startAddress += firstBatchSize - SCREEN_WIDTH_IN_TILES;
        int nextStartAddress = addNameTableIdToAddress(startAddress, nameTableId);
        loadTileInfoForRange(context, nextStartAddress, firstBatchSize, secondBatchSize);
    }

    private void loadTileInfoForRange(PpuContext context, int startTileAddress, int startIndex, int count) {
        for (int i = 0; i < count; i++) {
            int index = startIndex + i;
            context.backgroundTileIds[index] = ppuMemory.read(startTileAddress + i);
            context.backgroundPaletteIds[index] = getPaletteIdForTile(startTileAddress + i);
        }
    }

    public int getNameTableScanlineStartAddress(PpuContext context) {
        int startAddress = addNameTableIdToAddress(NAMETABLES_START, context.currentNameTableId);
        int row = context.currentScanline / TILE_HEIGHT;    // TODO: account for scrolling
        return startAddress + (row * SCREEN_WIDTH_IN_TILES);    // TODO: account for scrolling
    }

    /**
     * Convenience method to extract the nametable ID from an address it contains
     * @param address The address to use.
     * @return The nametable ID, from 0 to 3.
     */
    public int nameTableIdFromAddress(int address) {
        return (address & ADDRESS_NAMETABLE_MASK) >> ADDRESS_NAMETABLE_SHIFT;
    }

    /**
     * Convenience method to replace the nametable ID within an address with a different
     * nametable ID.  The position within the nametable remains the same.
     * @param address The address to use
     * @param nameTable The nametable to insert into the address
     * @return The address within the new nametable
     */
    public int addNameTableIdToAddress(int address, int nameTable) {
        return (address & ~ADDRESS_NAMETABLE_MASK) | (nameTable << ADDRESS_NAMETABLE_SHIFT);
    }

    /**
     * Maps a tile offset to the address of the attribute that defines its palette.
     * @param tileAddress Address of the tile of interest
     * @return Address of the attribute, defining four metablock palettes.
     */
    public int getPaletteIdForTile(int tileAddress) {
        // This is meta-confusing.  A 2x2 set of tiles makes up a block.  A 2x2 set of blocks
        // makes up a metablock:
        // ╔═════╤═════╤═════╤═════╗
        // ║  T  ┆     │  T  ┆     ║
        // ╟┄┄┄┄┄B┄┄┄┄┄┼┄┄┄┄┄B┄┄┄┄┄╢
        // ║     ┆     │     ┆     ║
        // ╟─────┼─────MB────┼─────╢
        // ║  T  ┆     │  T  ┆     ║
        // ╟┄┄┄┄┄B┄┄┄┄┄┼┄┄┄┄┄B┄┄┄┄┄╢
        // ║     ┆     │     ┆     ║
        // ╚═════╧═════╧═════╧═════╝
        // Each block shares a palette among its four tiles.  Each metablock defines the palette
        // ids for its four blocks, two bits each, making up an attribute byte.  IOW, the palette
        // ids for this picture are defined by a single byte.  So the best way to translate a tile
        // address to an attribute byte is to figure out its row and column, squish together each
        // consecutive set of four for both, then reassemble into an attribute address.

        int nameTable = nameTableIdFromAddress(tileAddress);
        int tileOffset = tileAddress & TILE_OFFSET_MASK;    // Relative to the start of the given nametable

        // For clarity, I've made each step explicit.  The optimizer should make it more efficient.
        int tileColumn = tileOffset & 0b11111;      // Within nametable
        int tileRow = (tileOffset >> 5) & 0b11111;  // Within nametable
        int attributeColumn = tileColumn >> 2;  // Squish by four to three bits
        int attributeRow = tileRow >> 2;        // Squish by four to three bits
        int attributeOffset = (attributeRow << 3) | attributeColumn;
        int attributeTableAddress = NAMETABLES_START + ATTRIBUTE_TABLE_OFFSET + attributeOffset;

        // Find the attribute byte and extract the palette id:
        //   Bits 0-1 = upper left
        //   Bits 2-3 = upper right
        //   Bits 4-5 = lower left
        //   Bits 6-7 = lower right
        // So the low bit of block column indicates left/right, and the low bit of block row indicates
        // upper/lower.  Use the tile position and squish by two.
        int attribute = ppuMemory.read(addNameTableIdToAddress(attributeTableAddress, nameTable));
        int blockColumn = (tileColumn >> 1) & 0b0001;
        int blockRow = (tileRow >> 1) & 0b0001;
        int shift = (blockColumn | (blockRow << 1)) << 1;
        return (attribute >> shift) & 0b0011;
    }
}
