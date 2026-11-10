package io.github.lightweighteditor;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main  extends Application {
    public static void main(String[] args) {
       System.out.println("Starting Application");
       System.out.println("If running headless in docker, type Ctrl C to exit the application");

        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        MainWindow mainController = new MainWindow(stage);
        mainController.show();
    }
}