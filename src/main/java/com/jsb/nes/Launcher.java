package com.jsb.nes;

import com.google.inject.Guice;
import com.google.inject.Injector;
import javafx.application.Application;

public class Launcher {

    public static void main(String[] args) {
        // Simple startup of standalone NES
//        Injector injector = Guice.createInjector(new NesModule());

        // This is the emulator.  We'll put it back once the graphics are settled
//        injector.getInstance(Nes.class).start();

        // This is the real FX-based application.  Once things are more
        // solid, we'll use this instead.
        Application.launch(NesApplication.class, args);
    }
}
