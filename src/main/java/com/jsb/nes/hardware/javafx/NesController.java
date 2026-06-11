package com.jsb.nes.hardware.javafx;

import com.jsb.nes.common.events.messages.NesPauseEvent;
import com.jsb.nes.common.events.messages.NesResetEvent;
import com.jsb.nes.common.events.messages.NesResumeEvent;
import com.jsb.nes.hardware.javafx.video.JavaFxVideo;
import com.jsb.nes.hardware.video.Display;
import com.jsb.nes.hardware.video.Video;
import jakarta.inject.Inject;
import javafx.application.Platform;
import javafx.fxml.FXML;

import static com.jsb.nes.common.events.EventType.NES_PAUSE;
import static com.jsb.nes.common.events.EventType.NES_RESET;
import static com.jsb.nes.common.events.EventType.NES_RESUME;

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
    }

    @FXML
    protected void onResetButtonClick() {
        System.out.println("Reset button clicked");
        NES_RESET.notify(new NesResetEvent());
    }

    @FXML
    protected void onPauseButtonClick() {
        System.out.println("Pause button clicked");
        NES_PAUSE.notify(new NesPauseEvent());
    }

    @FXML
    protected void onResumeButtonClick() {
        System.out.println("Resume button clicked");
        NES_RESUME.notify(new NesResumeEvent());
    }

}
