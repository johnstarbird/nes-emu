package com.jsb.nes;

import com.google.inject.Guice;
import com.google.inject.Injector;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Start point for the JavaFX application.
 * <br>
 * WARNING: This application uses both FXML and Guice to do dependency injection.  Any object
 * injected into a controller and also into another class must be annotated with @Singleton,
 * or there will be two instances of it.  And chances are, one of them won't be initialized
 * properly.
 */
public class NesApplication extends Application {

    private Injector injector;

    @Override
    public void init() {
        injector = Guice.createInjector(new NesModule());
    }

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(NesApplication.class.getResource("nes-main.fxml"));

        fxmlLoader.setControllerFactory(injector::getInstance);
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.sizeToScene();
        stage.show();
    }
}
