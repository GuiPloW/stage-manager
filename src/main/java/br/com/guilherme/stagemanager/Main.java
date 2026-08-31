package br.com.guilherme.stagemanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage stage)
            throws IOException {

        FXMLLoader loader =
                new FXMLLoader(
                        Main.class.getResource(
                                "/view/main-view.fxml"
                        )
                );

        Scene scene =
                new Scene(
                        loader.load(),
                        1100,
                        700
                );

        stage.setTitle("StageManager");
        stage.setScene(scene);

        stage.setMinWidth(950);
        stage.setMinHeight(600);

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}