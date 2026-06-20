package com.jsb.nes.ppu;

import com.jsb.nes.common.BitFields;
import jakarta.inject.Singleton;

import static com.jsb.nes.common.ByteUtil.BYTE_MASK;

/**
 * Manages the Object Attribute Memory.  This is separate from the PPU's addressable VRAM, and can
 * only be accessed via the PPUOAMADDR and PPUOAMDATA registers.  Typically, only the hardware DMA
 * uses those registers.
 */
@Singleton
public class Oam {
    private static int instanceCount = 0;

    public static final int OAM_SIZE = 256;
    public static final int SPRITE_ATTRIBUTES_SIZE = 4;

    // OAM actually contains unsigned bytes, but since it's largely bitfields, it's safer
    // to store them as ints.
    private final int[] oam = new int[OAM_SIZE];

    public Oam() {
        System.out.printf("Creating instance %d of %s%n", ++instanceCount, getClass().getSimpleName());
    }

    /**
     * Read a byte from OAM
     * @param address Address to read, from 0 to 255.
     * @return Data at the requested address.
     */
    public int read(int address) {
        return oam[address & BYTE_MASK];
    }

    /**
     * Write a byte to the given OAM address.
     * @param address Address to write, from 0 to 255.
     * @param data Value to put into OAM.
     */
    public void write(int address, int data) {
        oam[address & BYTE_MASK] = data & BYTE_MASK;
    }

    /**
     * Read all the attributes for one sprite in an easy-to-use object
     * @param spriteNum Number of the sprite, from 0 to 63.
     * @return The sprite attributes.
     */
    public SpriteAttributes getSpriteAttributes(int spriteNum) {
        int baseAddr = spriteNum * SPRITE_ATTRIBUTES_SIZE;
        return new SpriteAttributes(oam[baseAddr], oam[baseAddr + 1], oam[baseAddr + 2],
                oam[baseAddr + 3], spriteNum == 0);
    }

    /**
     * Easy to use representation of all attributes of a sprite.
     */
    public static class SpriteAttributes {

        private final int yPosition, tile, attributes, xPosition;
        private final boolean isSprite0;
        private final BitFields<TileFields> tileBitFields;
        private final BitFields<AttributeFields> attributeBitFields;

        public SpriteAttributes(int yPosition, int tile, int attributes, int xPosition, boolean isSprite0) {
            this.yPosition = yPosition;
            this.tile = tile;
            this.attributes = attributes;
            this.xPosition = xPosition;
            this.isSprite0 = isSprite0;

            this.tileBitFields = new BitFields<>(TileFields.class);
            this.attributeBitFields = new BitFields<>(AttributeFields.class);
        }

        public int getYPosition() {
            return yPosition;
        }

        public int get8x8TileId() {
            return tileBitFields.fromField(TileFields.TILE_FOR_8x8, tile);
        }

        public int get8x16TileId() {
            return tileBitFields.fromField(TileFields.TILE_FOR_8x16, tile);
        }

        public int getTileBankId() {
            return tileBitFields.fromField(TileFields.BANK_FOR_8x16, tile);
        }

        public int getPaletteId() {
            return attributeBitFields.fromField(AttributeFields.PALETTE_ID, attributes);
        }

        public boolean isPriority() {
            return attributeBitFields.flagFromField(AttributeFields.PRIORITY, attributes);
        }

        public boolean isFlipHorizontal() {
            return attributeBitFields.flagFromField(AttributeFields.FLIP_HORIZONTAL, attributes);
        }

        public boolean isFlipVertical() {
            return attributeBitFields.flagFromField(AttributeFields.FLIP_VERTICAL, attributes);
        }

        public int getXPosition() {
            return xPosition;
        }

        public boolean isSprite0() {
            return isSprite0;
        }

        private enum TileFields {
            @BitFields.BitField(size = 8, offset = 0) TILE_FOR_8x8,
            @BitFields.BitField(size = 1, offset = 0) BANK_FOR_8x16,
            @BitFields.BitField(size = 7, offset = 1) TILE_FOR_8x16
        }

        private enum AttributeFields {
            @BitFields.BitField(size = 2, offset = 0) PALETTE_ID,  // Indicates palette 4-7
            @BitFields.BitField(offset = 5) PRIORITY,              // 0 = In front of background, 1 = behind background
            @BitFields.BitField(offset = 6) FLIP_HORIZONTAL,
            @BitFields.BitField(offset = 7) FLIP_VERTICAL
        }
    }
}
