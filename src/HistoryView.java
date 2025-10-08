// Author: Jordan Lu
// Class: CSCI 5448
// Program: IronTrack
// Purpose: view & manage workout history + personal records
// Last Modified: 7/23/2025

import java.time.LocalDate;
import java.util.List;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.control.ButtonBar.ButtonData;
import java.util.Comparator;
import java.util.List;

public class HistoryView extends Application {

    private WorkoutDAO workoutDao = new WorkoutDAO();
    private PersonalRecordDAO prDao = new PersonalRecordDAO();
    private PRTracker prTracker = new PRTracker(prDao);

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();

        // top bar with title + nav buttons
        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(20, 20, 10, 20));
        topBar.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox();
        Label title = new Label("IronTrack");
        title.setId("title");
        Label subtitle = new Label("Train Smarter. Lift Stronger.");
        subtitle.setId("subtitle");
        titleBox.getChildren().addAll(title, subtitle);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button logBtn = new Button("Log Workout");
        Button resourcesBtn = new Button("Resources");
        logBtn.getStyleClass().add("button");
        resourcesBtn.getStyleClass().add("button");
        topBar.getChildren().addAll(titleBox, spacer, logBtn, resourcesBtn);
        root.setTop(topBar);

        // date-filter controls
        DatePicker fromDate = new DatePicker();
        DatePicker toDate = new DatePicker();
        Button filterBtn = new Button("filter");
        filterBtn.getStyleClass().add("button");
        HBox filterBox = new HBox(10,
                new Label("from:"), fromDate,
                new Label("to:"), toDate,
                filterBtn
        );
        filterBox.setAlignment(Pos.CENTER);
        filterBox.setPadding(new Insets(10));

        // workout history table
        TableView<Workout> table = new TableView<>();
        TableColumn<Workout, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(w
                -> new SimpleStringProperty(w.getValue().getDate().toString())
        );

        // ======= Factory Pattern =======
        TableColumn<Workout, String> exCol = new TableColumn<>("Exercise");
        exCol.setCellValueFactory(new PropertyValueFactory<>("exercise"));
        TableColumn<Workout, Integer> setsCol = new TableColumn<>("Sets");
        setsCol.setCellValueFactory(new PropertyValueFactory<>("sets"));
        TableColumn<Workout, Integer> repsCol = new TableColumn<>("Reps");
        repsCol.setCellValueFactory(new PropertyValueFactory<>("reps"));
        TableColumn<Workout, Double> weightCol = new TableColumn<>("Weight");
        weightCol.setCellValueFactory(new PropertyValueFactory<>("weight"));

        table.getColumns().addAll(dateCol, exCol, setsCol, repsCol, weightCol);
        List<Workout> workouts = workoutDao.getAllWorkouts();
        table.getItems().setAll(workouts);

        // lock table to show 5 rows then scroll
        double rowHeight = 24;
        double headerHeight = 28;
        double tblHeight = rowHeight * 5 + headerHeight;
        table.setFixedCellSize(rowHeight);
        table.setPrefHeight(tblHeight);
        table.setMaxHeight(tblHeight);
        table.setMinHeight(tblHeight);
        VBox.setVgrow(table, Priority.NEVER);

        // highlight PR rows
        table.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Workout w, boolean empty) {
                super.updateItem(w, empty);
                if (w == null || empty) {
                    setStyle("");
                } else {
                    PersonalRecord pr = prTracker.getRecord(w.getExercise());
                    boolean isPr = w.getWeight() == pr.getMaxWeight()
                            && w.getReps() == pr.getMaxReps();
                    setStyle(isPr ? "-fx-background-color: #e0ffe0;" : "");
                }
            }
        });

        // edit & delete buttons
        HBox actionBox = new HBox(10);
        actionBox.setAlignment(Pos.CENTER);
        actionBox.setPadding(new Insets(10));
        Button editBtn = new Button("edit selected");
        Button deleteBtn = new Button("delete selected");
        editBtn.getStyleClass().add("button");
        deleteBtn.getStyleClass().add("button");
        actionBox.getChildren().addAll(editBtn, deleteBtn);

        // personal-records table
        Label prLabel = new Label("personal records");
        prLabel.setId("sectionLabel");
        TableView<PersonalRecord> prTable = new TableView<>();
        prTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<PersonalRecord, String> prExCol = new TableColumn<>("exercise");
        TableColumn<PersonalRecord, Double> prWeightCol = new TableColumn<>("max weight");
        TableColumn<PersonalRecord, Integer> prRepsCol = new TableColumn<>("max reps");
        TableColumn<PersonalRecord, String> prDateCol = new TableColumn<>("date");

        prExCol.setCellValueFactory(new PropertyValueFactory<>("exercise"));
        prWeightCol.setCellValueFactory(new PropertyValueFactory<>("maxWeight"));
        prRepsCol.setCellValueFactory(new PropertyValueFactory<>("maxReps"));
        prDateCol.setCellValueFactory(pr
                -> new SimpleStringProperty(pr.getValue().getRecordDate().toString())
        );

        prTable.getColumns().addAll(prExCol, prWeightCol, prRepsCol, prDateCol);
        prTable.getItems().setAll(prDao.getAllPersonalRecords());
        prTable.setFixedCellSize(rowHeight);
        prTable.setPrefHeight(tblHeight);
        prTable.setMaxHeight(tblHeight);
        prTable.setMinHeight(tblHeight);
        VBox.setVgrow(prTable, Priority.NEVER);

        // assemble center layout
        VBox centerBox = new VBox(10,
                new Label("Workout History"),
                filterBox,
                table,
                actionBox,
                prLabel,
                prTable
        );
        centerBox.setPadding(new Insets(20));
        centerBox.setAlignment(Pos.TOP_CENTER);
        root.setCenter(centerBox);

        // navigation handlers
        logBtn.setOnAction(e -> new LogWorkoutView().start(primaryStage));
        resourcesBtn.setOnAction(e -> new RecommendationView().start(primaryStage));

        // filter handler
        filterBtn.setOnAction(e -> {
            LocalDate start = fromDate.getValue();
            LocalDate end = toDate.getValue();
            if (start == null || end == null) {
                showAlert("please select both dates");
                return;
            }
            table.getItems().setAll(
                    workoutDao.getWorkoutsByDateRange(start, end)
            );
        });

        // delete handler
        deleteBtn.setOnAction(e -> {
            Workout sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showAlert("please select a workout to delete");
                return;
            }

            String ex = sel.getExercise();
            // 1) delete from workouts table
            workoutDao.deleteWorkout(sel.getId());
            // 2) remove from the visible table
            table.getItems().remove(sel);

            // 3) see if any workouts remain for that exercise
            List<Workout> remaining = workoutDao.getWorkoutsByExercise(ex);
            if (remaining.isEmpty()) {
                // no more logs -> delete the PR
                prDao.deleteRecord(ex);
            } else {
                // still some workouts left -> recalc PR
                // find the workout with max weight, then max reps
                Workout best = remaining.stream()
                        .max(Comparator
                                .comparingDouble(Workout::getWeight)
                                .thenComparingInt(Workout::getReps))
                        .orElseThrow();
                PersonalRecord pr = new PersonalRecord(
                        ex,
                        best.getWeight(),
                        best.getReps(),
                        best.getDate()
                );
                // update the PR row
                prDao.update(pr);
            }

            // 4) refresh the PR table in the UI
            prTable.getItems().setAll(prDao.getAllPersonalRecords());
        });

        // edit handler
        editBtn.setOnAction(e -> {
            Workout sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showAlert("please select a workout to edit");
                return;
            }

            Dialog<Workout> dlg = new Dialog<>();
            dlg.setTitle("edit workout");
            ButtonType saveType = new ButtonType("save", ButtonData.OK_DONE);
            dlg.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

            TextField exField = new TextField(sel.getExercise());
            Spinner<Integer> setsSp = new Spinner<>(1, 20, sel.getSets());
            Spinner<Integer> repsSp = new Spinner<>(1, 50, sel.getReps());
            TextField wtField = new TextField(Double.toString(sel.getWeight()));

            GridPane gp = new GridPane();
            gp.setHgap(10);
            gp.setVgap(10);
            gp.addRow(0, new Label("exercise:"), exField);
            gp.addRow(1, new Label("sets:"), setsSp);
            gp.addRow(2, new Label("reps:"), repsSp);
            gp.addRow(3, new Label("weight:"), wtField);
            dlg.getDialogPane().setContent(gp);

            dlg.setResultConverter(btn -> {
                if (btn == saveType) {
                    try {
                        return new Workout(
                                sel.getId(),
                                exField.getText(),
                                setsSp.getValue(),
                                repsSp.getValue(),
                                Double.parseDouble(wtField.getText()),
                                sel.getDate()
                        );
                    } catch (NumberFormatException ex) {
                        showAlert("invalid number");
                    }
                }
                return null;
            });

            dlg.showAndWait().ifPresent(updated -> {
                workoutDao.updateWorkout(updated);
                table.getItems().setAll(workoutDao.getAllWorkouts());
                prTable.getItems().setAll(prDao.getAllPersonalRecords());
            });
        });

        // scene & show
        Scene scene = new Scene(root, 600, 900);
        scene.getStylesheets().add(
                getClass().getResource("css/style.css").toExternalForm()
        );
        primaryStage.setTitle("IronTrack – History & PRs");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // simple alert helper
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
