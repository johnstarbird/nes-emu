package com.jsb.nes.hardware.javafx.video;

import com.jsb.nes.hardware.video.Display;
import com.jsb.nes.hardware.video.Video;
import jakarta.inject.Inject;

public class JavaFxVideo implements Video {

    private final JavaFxDisplay display;

    @Inject
    public JavaFxVideo(JavaFxDisplay display) {
        this.display = display;
    }

    @Override
    public Display getDisplay() {
        return display;
    }
}
