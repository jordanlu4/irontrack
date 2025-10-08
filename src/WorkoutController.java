// Author: Jordan Lu
// Class: CSCI 5448
// Program: IronTrack
// Purpose: handles workout logging interactions
// Last Modified: 7/18/2025

import java.time.LocalDate;

import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

public class WorkoutController {
    @FXML
    private TextField exerciseField;
    @FXML
    private TextField setsField;
    @FXML
    private TextField repsField;
    @FXML
    private TextField weightField;
    @FXML
    private Button logButton;
    @FXML
    private Button historyButton;

    private WorkoutDAO workoutDao = new WorkoutDAO();
    private PersonalRecordDAO prDao = new PersonalRecordDAO(); // dao for personal records
    private PRTracker prTracker = new PRTracker(prDao); // inject dao into tracker

    // called when the "log workout" button is pressed
    @FXML
    private void onLogButton(ActionEvent event) {
        // read and parse user inputs
        String exercise = exerciseField.getText();
        int sets       = Integer.parseInt(setsField.getText());
        int reps       = Integer.parseInt(repsField.getText());
        double weight  = Double.parseDouble(weightField.getText());
        LocalDate date = LocalDate.now();

        // create workout (uses 5-arg constructor)
        Workout w = new Workout(exercise, sets, reps, weight, date);

        // persist workout + pr logic lives in WorkoutDAO
        workoutDao.insertWorkout(w);

        // notify user
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("info");
        alert.setHeaderText(null);
        alert.setContentText("workout logged!");
        alert.showAndWait();

        // clear fields for next entry
        exerciseField.clear();
        setsField.clear();
        repsField.clear();
        weightField.clear();
    }

    // called when the "history" button is pressed
    @FXML
    private void onHistoryButton(ActionEvent event) {
        // reuse current window to show history view
        Stage stage = (Stage) historyButton.getScene().getWindow();
        new HistoryView().start(stage);
    }
}
