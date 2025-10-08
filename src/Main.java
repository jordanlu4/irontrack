// Author: Jordan Lu
// Class: CSCI 5448
// Program: IronTrack
// Purpose: Main 
// Last Modified: 7/15/2025

import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        new LogWorkoutView().start(stage);
    }

    public static void main(String[] args) {
        launch();
    }
}
