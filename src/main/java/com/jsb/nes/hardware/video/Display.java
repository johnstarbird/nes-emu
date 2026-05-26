package com.jsb.nes.hardware.video;

abstract public class Display {

    /**
     * Plot a pixel on the screen
     * @param x X-coordinate from 0 (left) to 255 (right)
     * @param y Y-coordinate from 0 (top) to 240 (bottom)
     * @param argb Color in alpha-red-green-blue format.
     */
    public abstract void plot(int x, int y, int argb);

    /**
     * Plot an entire scanline.  This method is preferred because it transfers the
     * data much more efficiently.
     * @param scanline The scanline number, from 0 to 239.
     * @param data The scanline data, a 256 element int buffer.
     */
    public abstract void plotScanline(int scanline, int[] data);

    /**
     * Call to indicate that the image is fully drawn.  There should be no more interactions
     * with this screen after this method is called.
     */
    public abstract void done();
}
