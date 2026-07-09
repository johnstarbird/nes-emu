package com.jsb.nes.ppu;

import com.jsb.nes.ppu.Oam.SpriteAttributes;
import jakarta.inject.Inject;

import java.util.Arrays;

import static com.jsb.nes.ppu.PpuConstants.MAX_SPRITES_PER_SCANLINE;
import static com.jsb.nes.ppu.PpuConstants.NUM_SPRITES;
import static com.jsb.nes.ppu.PpuConstants.SPRITE_8x16_HEIGHT;
import static com.jsb.nes.ppu.PpuConstants.SPRITE_8x8_HEIGHT;
import static com.jsb.nes.ppu.PpuConstants.VISIBLE_SCREEN_HEIGHT;

/**
 * This class is used to determine which sprites exist on each scanline.  The actual hardware
 * polls all the sprites at each scanline to see which ones are visible.  Great for hardware,
 * horribly inefficient in software.
 * <br>
 * Since you can't write to OAM safely while the screen is drawing, we can compute everything
 * once per frame.  We have an array of scanlines, and each one has an array of sprites that
 * it contains.  Instead of going through all the sprites for each scanline, we can go through
 * all the sprites once and keep track of which scanlines each one intersects.
 * <br>
 * We can also keep track of whether any scanline overflows with more than eight sprites.  We
 * keep track of the lowest number scanline where that happens, so we know when to trigger
 * the status bit.
 */
public class SpriteSorter {

    private final Oam oam;

    private final SpriteAttributes[][] scanlineSprites = new SpriteAttributes[VISIBLE_SCREEN_HEIGHT][];
    private final int[] scanlineSpriteCounts = new int[VISIBLE_SCREEN_HEIGHT];
    private int overflowScanline;

    @Inject
    public SpriteSorter(Oam oam) {
        Arrays.setAll(scanlineSprites, i -> new SpriteAttributes[MAX_SPRITES_PER_SCANLINE]);
        this.oam = oam;
    }

    /**
     * Evaluate the sprites to determine which sprites are present within each scanline
     * @param is8x8 True if sprites are 8x8, false if 8x16.
     */
    public void evaluate(boolean is8x8) {
        // Initialize all our data.  Null out all the previous sprites to prevent them from leaking memory.
        Arrays.stream(scanlineSprites).forEach(array -> Arrays.fill(array, null));
        Arrays.fill(scanlineSpriteCounts, 0);
        overflowScanline = Integer.MAX_VALUE;
        int spriteLines = is8x8 ? SPRITE_8x8_HEIGHT : SPRITE_8x16_HEIGHT;

        for (int i = 0; i < NUM_SPRITES; i++) {
            SpriteAttributes spriteAttributes = oam.getSpriteAttributes(i);

            // Go from 1 to sprite height instead of 0 to (sprite height - 1), because the actual
            // scanlines that the sprite covers are shifted down one due to render pipeline delay.
            for (int line = 1; line <= spriteLines; line++) {
                int scanline = spriteAttributes.getYPosition() + line;
                if (scanline >= VISIBLE_SCREEN_HEIGHT) {
                    break;
                }
                addSpriteLine(spriteAttributes, scanline);
            }
        }
    }

    private void addSpriteLine(SpriteAttributes attributes, int scanline) {
        if (scanlineSpriteCounts[scanline] == MAX_SPRITES_PER_SCANLINE) {
            if (scanline < overflowScanline) {
                overflowScanline = scanline;
            }
            return;
        }

        int spriteIndex = scanlineSpriteCounts[scanline]++;
        scanlineSprites[scanline][spriteIndex] = attributes;
    }

    /**
     * Indicate whether the given scanline is the first one to overflow sprites on this frame.
     * @param scanline The scanline of interest.
     * @return True if the scanline was the first to overflow, false otherwise.
     */
    public boolean isOverflow(int scanline) {
        return scanline == overflowScanline;
    }

    /**
     * Get the list of sprites that will be drawn on the given scanline.  They are presented in
     * reverse order of their id, so they can be drawn in array order.
     * @param scanline The scanline of interest
     * @return An array with the sprites for the scanline, as convenient attribute objects.
     */
    public SpriteAttributes[] getSprites(int scanline) {
        int count = scanlineSpriteCounts[scanline];
        SpriteAttributes[] spriteList = new SpriteAttributes[count];
        for (int i = 0; i < count; i++) {
            spriteList[i] = scanlineSprites[scanline][count - i - 1];
        }
        return spriteList;
    }
}
