package com.jsb.nes;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.jsb.nes.hardware.javafx.video.JavaFxVideo;
import com.jsb.nes.hardware.video.Video;
import jakarta.inject.Qualifier;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

public class NesModule extends AbstractModule {
    @Qualifier
    @Target({ FIELD, PARAMETER, METHOD })
    @Retention(RUNTIME)
    public @interface Message {}


    @Provides
    @Message
    static String provideMessage() {
        return "hello world";
    }

    /**
     * This configuration isn't strictly necessary, but it's the first step in supporting
     * multiple platforms, should that ever happen.
     */
    @Override
    protected void configure() {
        bind(Video.class).to(JavaFxVideo.class);
    }
}
