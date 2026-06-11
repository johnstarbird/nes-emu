package com.jsb.nes.hardware.javafx.video;

import com.jsb.nes.hardware.video.Display;
import jakarta.inject.Singleton;
import javafx.application.Platform;
import javafx.scene.image.PixelBuffer;

import java.nio.IntBuffer;

@Singleton
public class JavaFxDisplay extends Display {

    private PixelBuffer<IntBuffer> pixelBuffer;
    private IntBuffer buffer;

    /**
     * Method to initialize this Display, called by the controller. We can't do it at construction
     * since the PixelBuffer doesn't exist in the controller until later.  Instead, the controller
     * will call us during its post-instantiation initialize routine.
     * @param pixelBuffer Pixel buffer we're being initialized with.
     */
    void init(PixelBuffer<IntBuffer> pixelBuffer) {
        this.pixelBuffer = pixelBuffer;
        buffer = pixelBuffer.getBuffer();
    }
    
    @Override
    public void plot(int x, int y, int argb) {
        buffer.put(x + y * 256, argb);
    }

    @Override
    public void plotScanline(int scanline, int[] data) {
        buffer.put(scanline * 256, data);
    }

    @Override
    public void done() {
        Platform.runLater(() -> pixelBuffer.updateBuffer(callback -> null));
    }
}
