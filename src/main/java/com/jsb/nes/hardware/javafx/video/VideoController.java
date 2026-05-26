package com.jsb.nes.hardware.javafx.video;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelBuffer;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;

import java.nio.IntBuffer;

@Singleton
public class VideoController {

    @FXML
    private ImageView displayView;
    private PixelBuffer<IntBuffer> pixelBuffer;

    private final JavaFxDisplay display;

    @Inject
    public VideoController(JavaFxDisplay display) {
        this.display = display;
    }

    @FXML
    private void initialize() {
        IntBuffer intBuffer = IntBuffer.allocate(256 * 240);
        pixelBuffer = new PixelBuffer<>(256, 240, intBuffer, PixelFormat.getIntArgbPreInstance());
        WritableImage image = new WritableImage(pixelBuffer);
        displayView.setImage(image);
        display.init(pixelBuffer);
    }

    PixelBuffer<IntBuffer> getPixelBuffer() {
        return pixelBuffer;
    }
}
