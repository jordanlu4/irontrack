// Author: Jordan Lu
// Class: CSCI 5448
// Program: IronTrack
// Purpose: First Interaction, workout view (with PR tracking)
// Last Modified: 7/23/2025

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class LogWorkoutView extends Application {

    // DAOs and tracker for workouts & PRs
    private WorkoutDAO workoutDao       = new WorkoutDAO();
    private PersonalRecordDAO prDao     = new PersonalRecordDAO();
    private PRTracker prTracker         = new PRTracker(prDao);

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();

        // top bar with title + nav buttons 
        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(20,20,10,20));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPrefWidth(Double.MAX_VALUE);

        VBox titleBox = new VBox();
        Label title    = new Label("IronTrack");
        title.setId("title");
        Label subtitle = new Label("Train Smarter. Lift Stronger.");
        subtitle.setId("subtitle");
        titleBox.getChildren().addAll(title, subtitle);
        titleBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(titleBox, Priority.ALWAYS);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        Button historyBtn   = new Button("History");
        Button resourcesBtn = new Button("Resources");
        historyBtn.getStyleClass().add("button");
        resourcesBtn.getStyleClass().add("button");
        buttonBox.getChildren().addAll(historyBtn, resourcesBtn);

        topBar.getChildren().addAll(titleBox, spacer, buttonBox);
        root.setTop(topBar);

        // build dropdown list from defaults + DB 
        Set<String> masterSet = new LinkedHashSet<>(DefaultExercises.getDefaultExercises());
        masterSet.addAll(workoutDao.getAllExerciseNames());
        List<String> masterList = new ArrayList<>(masterSet);

        ObservableList<String> comboItems = FXCollections.observableArrayList(masterList);
        ComboBox<String> exerciseCombo = new ComboBox<>(comboItems);
        exerciseCombo.setEditable(true);
        exerciseCombo.setPromptText("Exercise");
        exerciseCombo.getStyleClass().add("text-field");

        // type-ahead filtering
        // ======= Observer Pattern =======
        exerciseCombo.getEditor().textProperty().addListener((obs, oldText, newText) -> {
            if (newText == null || newText.isEmpty()) {
                exerciseCombo.setItems(FXCollections.observableArrayList(masterList));
            } else {
                String lower = newText.toLowerCase();
                List<String> filtered = masterList.stream()
                    .filter(name -> name.toLowerCase().contains(lower))
                    .collect(Collectors.toList());
                exerciseCombo.setItems(FXCollections.observableArrayList(filtered));
            }
            exerciseCombo.show();
        });

        // sets & reps spinners
        Spinner<Integer> setsSpinner = new Spinner<>(1,20,3);
        setsSpinner.getStyleClass().add("spinner");
        Spinner<Integer> repsSpinner = new Spinner<>(1,50,10);
        repsSpinner.getStyleClass().add("spinner");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);
        grid.add(new Label("Sets:"), 0,0);
        grid.add(setsSpinner,   1,0);
        grid.add(new Label("Reps:"), 0,1);
        grid.add(repsSpinner,   1,1);

        // weight field
        TextField weightField = new TextField();
        weightField.setPromptText("Weight (lbs)");
        weightField.getStyleClass().add("text-field");

        // log button
        Button logBtn = new Button("Log Workout");
        logBtn.getStyleClass().add("button");

        // assemble form
        VBox form = new VBox(10);
        form.setPadding(new Insets(40));
        form.setAlignment(Pos.CENTER);
        Label logLabel = new Label("Log Workout");
        logLabel.setId("logLabel");
        form.getChildren().addAll(
            logLabel,
            exerciseCombo,
            grid,
            weightField,
            logBtn
        );
        root.setCenter(form);

        // log button handler: insert workout + update PRs
        logBtn.setOnAction(e -> {
            String exercise = exerciseCombo.getEditor().getText().trim();
            String weightText = weightField.getText().trim();
            if (exercise.isEmpty() || weightText.isEmpty()) {
                showAlert("please fill in all fields.");
                return;
            }
            int sets = setsSpinner.getValue();
            int reps = repsSpinner.getValue();
            double weight;
            try {
                weight = Double.parseDouble(weightText);
            } catch (NumberFormatException ex) {
                showAlert("weight must be a number.");
                return;
            }

            // 1) save workout
            Workout w = new Workout(exercise, sets, reps, weight, LocalDate.now());
            workoutDao.insertWorkout(w);

            // 2) update PRTracker and persist
            prTracker.updateWithWorkout(w);
            PersonalRecord pr = prTracker.getRecord(exercise);
            if (prDao.exists(exercise)) {
                prDao.update(pr);
            } else {
                prDao.insert(pr);
            }

            showAlert("workout logged successfully!");

            // 3) update combo list if new entry
            if (!masterList.contains(exercise)) {
                masterList.add(exercise);
                comboItems.setAll(masterList);
            }

            // 4) reset form
            exerciseCombo.getEditor().clear();
            setsSpinner.getValueFactory().setValue(3);
            repsSpinner.getValueFactory().setValue(10);
            weightField.clear();
        });

        // history button handler
        historyBtn.setOnAction(e -> {
            Stage stage = (Stage) historyBtn.getScene().getWindow();
            new HistoryView().start(stage);
        });

        resourcesBtn.setOnAction(e -> {
            Stage stage = (Stage) resourcesBtn.getScene().getWindow();
            new RecommendationView().start(stage);
        });


        // scene & show
        Scene scene = new Scene(root, 500, 500);
        scene.getStylesheets().add(
            getClass().getResource("css/style.css").toExternalForm()
        );
        primaryStage.setTitle("IronTrack");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("info");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

