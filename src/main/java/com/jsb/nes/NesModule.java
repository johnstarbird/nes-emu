package com.jsb.nes;

import com.google.inject.AbstractModule;
import com.google.inject.BindingAnnotation;
import com.google.inject.Provides;
import com.jsb.nes.controller.Controller;
import com.jsb.nes.controller.ControllerButton;
import com.jsb.nes.hardware.controller.HwController;
import com.jsb.nes.hardware.javafx.controller.KeyboardController;
import com.jsb.nes.hardware.javafx.controller.KeyboardControllerController;
import com.jsb.nes.hardware.javafx.video.JavaFxVideo;
import com.jsb.nes.hardware.video.Video;
import jakarta.inject.Qualifier;
import javafx.scene.input.KeyCode;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import java.util.EnumMap;
import java.util.Map;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

public class NesModule extends AbstractModule {

    // TODO:  The "hello world" stuff was just to learn how JavaFX worked.  It should be
    // TODO:  removed when I can figure out how without breaking anything.
    @Qualifier
    @Target({ FIELD, PARAMETER, METHOD })
    @Retention(RUNTIME)
    public @interface Message {}

    @Provides
    @Message
    static String provideMessage() {
        return "hello world";
    }


    /*
     * Bindings from hardware-specific controllers to generic controllers
    */
    @BindingAnnotation
    @Target({ FIELD, PARAMETER, METHOD })
    @Retention(RUNTIME)
    public @interface Controller1 {}

    @BindingAnnotation
    @Target({ FIELD, PARAMETER, METHOD })
    @Retention(RUNTIME)
    public @interface Controller2 {}

    @Provides
    @Controller1
    static Controller controller1Provider(@HwController1 HwController hwController1) {
        return new Controller(hwController1);
    }

    @Provides
    @Controller2
    static Controller controller2Provider(@HwController2 HwController hwController2) {
        return new Controller(hwController2);
    }

    /*
     * Bindings defining hardware-specific controllers
     */
    @BindingAnnotation
    @Target({ FIELD, PARAMETER, METHOD })
    @Retention(RUNTIME)
    public @interface HwController1 {}

    @BindingAnnotation
    @Target({ FIELD, PARAMETER, METHOD })
    @Retention(RUNTIME)
    public @interface HwController2 {}

    @Provides
    @HwController1
    static HwController hwController1Provider(@Controller1DefaultMapping Map<ControllerButton, KeyCode> map,
                                              KeyboardControllerController controller) {
        return new KeyboardController(map, controller);
    }

    @Provides
    @HwController2
    static HwController hwController2Provider(@Controller2DefaultMapping Map<ControllerButton, KeyCode> map,
                                              KeyboardControllerController controller) {
        return new KeyboardController(map, controller);
    }

    /*
     * Providers of default hardware-specific key bindings to the controllers
     */
    @Qualifier
    @Target({ FIELD, PARAMETER, METHOD })
    @Retention(RUNTIME)
    public @interface Controller1DefaultMapping {}

    @Qualifier
    @Target({ FIELD, PARAMETER, METHOD })
    @Retention(RUNTIME)
    public @interface Controller2DefaultMapping {}

    @Provides
    @Controller1DefaultMapping
    static Map<ControllerButton, KeyCode> controller1DefaultMapping() {
        Map<ControllerButton, KeyCode> mapping = new EnumMap<>(ControllerButton.class);
        mapping.put(ControllerButton.A, KeyCode.COMMA);
        mapping.put(ControllerButton.B, KeyCode.PERIOD);
        mapping.put(ControllerButton.SELECT, KeyCode.O);
        mapping.put(ControllerButton.START, KeyCode.P);
        mapping.put(ControllerButton.UP, KeyCode.W);
        mapping.put(ControllerButton.DOWN, KeyCode.S);
        mapping.put(ControllerButton.LEFT, KeyCode.A);
        mapping.put(ControllerButton.RIGHT, KeyCode.D);
        return mapping;
    }

    @Provides
    @Controller2DefaultMapping
    static Map<ControllerButton, KeyCode> controller2DefaultMapping() {
        Map<ControllerButton, KeyCode> mapping = new EnumMap<>(ControllerButton.class);
        mapping.put(ControllerButton.A, KeyCode.NUMPAD0);
        mapping.put(ControllerButton.B, KeyCode.NUMPAD1);
        mapping.put(ControllerButton.SELECT, KeyCode.NUMPAD2);
        mapping.put(ControllerButton.START, KeyCode.NUMPAD3);
        mapping.put(ControllerButton.UP, KeyCode.NUMPAD4);
        mapping.put(ControllerButton.DOWN, KeyCode.NUMPAD5);
        mapping.put(ControllerButton.LEFT, KeyCode.NUMPAD6);
        mapping.put(ControllerButton.RIGHT, KeyCode.NUMPAD7);
        return mapping;
    }

    @Override
    protected void configure() {
        // Not technically necessary, but good practice
        bind(Video.class).to(JavaFxVideo.class);
    }
}
