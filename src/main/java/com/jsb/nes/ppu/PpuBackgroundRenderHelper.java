package com.jsb.nes.ppu;

import com.jsb.nes.ppu.register.internal.Loopy;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import static com.jsb.nes.ppu.PpuConstants.ATTRIBUTE_TABLE_OFFSET;
import static com.jsb.nes.ppu.PpuConstants.NAMETABLES_START;
import static com.jsb.nes.ppu.PpuConstants.NAMETABLE_SIZE;
import static com.jsb.nes.ppu.PpuConstants.SCREEN_WIDTH_IN_TILES;
import static com.jsb.nes.ppu.PpuConstants.TILE_HEIGHT;

@Singleton
public class PpuBackgroundRenderHelper {
    private static final int TILE_OFFSET_MASK = 0x03FF;     // To mask the relative offset in the nametable from the address
    private static final int ADDRESS_NAMETABLE_MASK = 0x0C00;   // To mask off the nametable id from the address
    private static final int ADDRESS_NAMETABLE_SHIFT = 10;      // Number of bits to shift to get the nametable id

    public final PpuMemory ppuMemory;
    public final Loopy loopyRegister;

    @Inject
    public PpuBackgroundRenderHelper(PpuMemory ppuMemory, Loopy loopyRegister) {
        this.ppuMemory = ppuMemory;
        this.loopyRegister = loopyRegister;
    }

    public void loadTileInfoForRow(PpuContext context) {
        for (int i = 0; i < SCREEN_WIDTH_IN_TILES + 1; i++) {
            int address = NAMETABLES_START + loopyRegister.getVAsAddressOffset();
            context.backgroundTileIds[i] = ppuMemory.read(address);
            context.backgroundPaletteIds[i] = getPaletteIdForCurrentTile();
            loopyRegister.incrementXScroll();
        }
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
     * @return Address of the attribute, defining four metablock palettes.
     */
    public int getPaletteIdForCurrentTile() {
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

        int nameTable = loopyRegister.getNametable();
        int tileColumn = loopyRegister.getCoarseX();
        int tileRow = loopyRegister.getCoarseY();
        int attributeColumn = tileColumn >> 2;  // Squish by four to three bits
        int attributeRow = tileRow >> 2;        // Squish by four to three bits
        int attributeOffset = (attributeRow << 3) | attributeColumn;
        int attributeTableAddress = NAMETABLES_START + (nameTable * NAMETABLE_SIZE)
                + ATTRIBUTE_TABLE_OFFSET + attributeOffset;

        // Find the attribute byte and extract the palette id:
        //   Bits 0-1 = upper left
        //   Bits 2-3 = upper right
        //   Bits 4-5 = lower left
        //   Bits 6-7 = lower right
        // So the low bit of block column indicates left/right, and the low bit of block row indicates
        // upper/lower.  Use the tile position and squish by two.
        int attribute = ppuMemory.read(attributeTableAddress);
        int blockColumn = (tileColumn >> 1) & 0b0001;
        int blockRow = (tileRow >> 1) & 0b0001;
        int shift = (blockColumn | (blockRow << 1)) << 1;
        return (attribute >> shift) & 0b0011;
    }

//    public int getPaletteIdForTile(int tileAddress) {
//        // This is meta-confusing.  A 2x2 set of tiles makes up a block.  A 2x2 set of blocks
//        // makes up a metablock:
//        // ╔═════╤═════╤═════╤═════╗
//        // ║  T  ┆     │  T  ┆     ║
//        // ╟┄┄┄┄┄B┄┄┄┄┄┼┄┄┄┄┄B┄┄┄┄┄╢
//        // ║     ┆     │     ┆     ║
//        // ╟─────┼─────MB────┼─────╢
//        // ║  T  ┆     │  T  ┆     ║
//        // ╟┄┄┄┄┄B┄┄┄┄┄┼┄┄┄┄┄B┄┄┄┄┄╢
//        // ║     ┆     │     ┆     ║
//        // ╚═════╧═════╧═════╧═════╝
//        // Each block shares a palette among its four tiles.  Each metablock defines the palette
//        // ids for its four blocks, two bits each, making up an attribute byte.  IOW, the palette
//        // ids for this picture are defined by a single byte.  So the best way to translate a tile
//        // address to an attribute byte is to figure out its row and column, squish together each
//        // consecutive set of four for both, then reassemble into an attribute address.
//
//        int nameTable = nameTableIdFromAddress(tileAddress);
//        int tileOffset = tileAddress & TILE_OFFSET_MASK;    // Relative to the start of the given nametable
//
//        // For clarity, I've made each step explicit.  The optimizer should make it more efficient.
//        int tileColumn = tileOffset & 0b11111;      // Within nametable
//        int tileRow = (tileOffset >> 5) & 0b11111;  // Within nametable
//        int attributeColumn = tileColumn >> 2;  // Squish by four to three bits
//        int attributeRow = tileRow >> 2;        // Squish by four to three bits
//        int attributeOffset = (attributeRow << 3) | attributeColumn;
//        int attributeTableAddress = NAMETABLES_START + ATTRIBUTE_TABLE_OFFSET + attributeOffset;
//
//        // Find the attribute byte and extract the palette id:
//        //   Bits 0-1 = upper left
//        //   Bits 2-3 = upper right
//        //   Bits 4-5 = lower left
//        //   Bits 6-7 = lower right
//        // So the low bit of block column indicates left/right, and the low bit of block row indicates
//        // upper/lower.  Use the tile position and squish by two.
//        int attribute = ppuMemory.read(addNameTableIdToAddress(attributeTableAddress, nameTable));
//        int blockColumn = (tileColumn >> 1) & 0b0001;
//        int blockRow = (tileRow >> 1) & 0b0001;
//        int shift = (blockColumn | (blockRow << 1)) << 1;
//        return (attribute >> shift) & 0b0011;
//    }
}
