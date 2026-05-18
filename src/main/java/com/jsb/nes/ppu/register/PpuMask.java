package com.jsb.nes.ppu.register;

import com.jsb.nes.common.BitFields;
import com.jsb.nes.common.BitfieldRegister8;

/**
 * PPU-MASK register, mapped to $2001 on the CPU bus.  This implementation allows reading of individual
 * fields, though in reality it is a write-only register.  Field getters should only be used internally
 * by the PPU.
 */
public class PpuMask extends BitfieldRegister8<PpuMask.PpuMaskFields> {

    public PpuMask() {
        super(PpuMaskFields.class);
    }

    /**
     * Returns the value of the grayscale flag
     * @return Boolean value of the grayscale flag.
     */
    public boolean isGrayscale() {
        return isField(PpuMaskFields.GRAYSCALE);
    }

    /**
     * Indicates whether the leftmost eight pixels of the background are shown.
     * @return Boolean value indicating whether the leftmost eight pixels of the background are shown.
     */
    public boolean isBackgroundLeft8Shown() {
        return isField(PpuMaskFields.SHOW_BACKGROUND_LEFT_8);
    }

    /**
     * Indicates whether sprites are shown in the leftmost eight pixels of the screen.
     * @return Boolean value indicating whether sprites are shown in the leftmost eight pixels of the screen.
     */
    public boolean isSpriteLeft8Shown() {
        return isField(PpuMaskFields.SHOW_SPRITE_LEFT_8);
    }

    /**
     * Indicates whether the background is rendered.
     * @return Boolean value indicating whether the background is rendered.
     */
    public boolean isBackgroundRenderingEnabled() {
        return isField(PpuMaskFields.ENABLE_BACKGROUND_RENDER);
    }

    /**
     * Indicates whether sprites are rendered.
     * @return Boolean value indicating whether sprites are rendered.
     */
    public boolean isSpriteRenderingEnabled() {
        return isField(PpuMaskFields.ENABLE_SPRITE_RENDER);
    }

    /**
     * Indicates whether the red component in pixels is emphasized.
     * @return Boolean value indicating whether the red component in pixels is emphasized.
     */
    public boolean isRedEmphasized() {
        return isField(PpuMaskFields.EMPHASIZE_RED);
    }

    /**
     * Indicates whether the green component in pixels is emphasized.
     * @return Boolean value indicating whether the green component in pixels is emphasized.
     */
    public boolean isGreenEmphasized() {
        return isField(PpuMaskFields.EMPHASIZE_GREEN);
    }

    /**
     * Indicates whether the blue component in pixels is emphasized.
     * @return Boolean value indicating whether the blue component in pixels is emphasized.
     */
    public boolean isBlueEmphasized() {
        return isField(PpuMaskFields.EMPHASIZE_BLUE);
    }

    /**
     * Returns the color emphasis of all three color components as a three-bit quantity.
     * @return Color emphasis of all three color components.
     */
    public int getColorEmphasis() {
        return getField(PpuMaskFields.COLOR_EMPHASIS);
    }

    public enum PpuMaskFields {
        @BitFields.BitField(offset=0) GRAYSCALE,                  // 0 = normal, 1 = grayscale
        @BitFields.BitField(offset=1) SHOW_BACKGROUND_LEFT_8,     // 0 = hide left 8 pixels of bg, 1 = show
        @BitFields.BitField(offset=2) SHOW_SPRITE_LEFT_8,         // 0 = hide left 8 pixels of sprites, 1 = show
        @BitFields.BitField(offset=3) ENABLE_BACKGROUND_RENDER,   // 0 = disable, 1 = enable
        @BitFields.BitField(offset=4) ENABLE_SPRITE_RENDER,       // 0 = disable, 1 = enable
        @BitFields.BitField(offset=5) EMPHASIZE_RED,              // 0 = normal, 1 = emphasized (NTSC only)
        @BitFields.BitField(offset=6) EMPHASIZE_GREEN,            // 0 = normal, 1 = emphasized (NTSC only)
        @BitFields.BitField(offset=7) EMPHASIZE_BLUE,             // 0 = normal, 1 = emphasized
        @BitFields.BitField(offset = 5, size = 3) COLOR_EMPHASIS  // For convenience, all emphasis at once
    }
}
