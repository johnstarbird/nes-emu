package com.jsb.nes.ppu;

import com.jsb.nes.hardware.video.Video;
import jakarta.inject.Inject;

public class Ppu {

    private final Video video;

    @Inject
    public Ppu(Video video) {
        this.video = video;
    }
}
