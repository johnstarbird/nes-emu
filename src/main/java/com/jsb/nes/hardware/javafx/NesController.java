package com.jsb.nes.hardware.javafx;

import com.jsb.nes.hardware.javafx.video.JavaFxVideo;
import com.jsb.nes.hardware.video.Display;
import com.jsb.nes.hardware.video.Video;
import jakarta.inject.Inject;
import javafx.application.Platform;
import javafx.fxml.FXML;

public class NesController {

    private final Video video;
    private Display display;

    @Inject
    public NesController(JavaFxVideo video) {
        this.video = video;
    }

    @FXML
    protected void onQuitButtonClick() {
        Platform.exit();
    }

    @FXML
    protected void onLoadButtonClick() {
        System.out.println("Load button clicked");
        display = video.getDisplay();
        for (int i = 0; i < 240; i++) {
            display.plot(i, i, 0xFFFF0000);
            display.plot(i+1, i, 0xFFFF0000);
            display.plot(i+2, i, 0xFFFF0000);
        }
    }

    @FXML
    protected void onResetButtonClick() {
        System.out.println("Reset button clicked");
        display.done();
    }

}
