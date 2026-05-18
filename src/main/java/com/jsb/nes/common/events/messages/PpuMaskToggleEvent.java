package com.jsb.nes.common.events.messages;

import com.jsb.nes.common.events.Event;

public class PpuMaskToggleEvent extends Event {

    public final boolean renderToggle;
    public final boolean backgroundRender;
    public final boolean spriteRender;

    /**
     * The PPUMASK register has been written.  This is used to simulate a 4 dot delay when rendering
     * is turned on or off.
     * @param renderToggle Whether system-wide rendering has been toggled.  Rendering is turned off
     *                     when both background and sprite rendering is disabled, and turned on
     *                     when either is.
     * @param backgroundRender New value of the background render flag.  Doesn't necessarily indicate
     *                         that the value has changed.
     * @param spriteRender New value of the sprite render flag.  Doesn't necessarily indicate that
     *                     the value has changed.
     */
    public PpuMaskToggleEvent(boolean renderToggle, boolean backgroundRender, boolean spriteRender) {
        this.renderToggle = renderToggle;
        this.backgroundRender = backgroundRender;
        this.spriteRender = spriteRender;
    }
}
