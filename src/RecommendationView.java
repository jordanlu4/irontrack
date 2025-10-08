// RecommendationView.java
// Author: Jordan Lu
// Class: CSCI 5448
// Program: IronTrack
// Purpose: Resource browser view with inline workout‑demo video link
// Last Modified: 7/23/2025

import java.awt.Desktop;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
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

public class RecommendationView extends Application {

    private WorkoutDAO workoutDao = new WorkoutDAO();

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();

        // top bar 
        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(20,20,10,20));
        topBar.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(2,
            new Label("IronTrack"),
            new Label("Train Smarter. Lift Stronger.")
        );
        titleBox.getChildren().forEach(node -> {
            if (node instanceof Label) ((Label)node).setId(
                ((Label)node).getText().equals("IronTrack") ? "title" : "subtitle"
            );
        });
        titleBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(titleBox, Priority.ALWAYS);

        Button logBtn     = new Button("Log Workout");
        Button historyBtn = new Button("History");
        logBtn.getStyleClass().add("button");
        historyBtn.getStyleClass().add("button");
        HBox navBox = new HBox(10, logBtn, historyBtn);
        navBox.setAlignment(Pos.CENTER_RIGHT);

        topBar.getChildren().addAll(titleBox, navBox);
        root.setTop(topBar);

        //Workout Demos section
        Label demosLabel = new Label("Workout Demos");
        demosLabel.setId("sectionLabel");

        // build autocomplete list
        Set<String> masterSet = new LinkedHashSet<>(DefaultExercises.getDefaultExercises());
        masterSet.addAll(workoutDao.getAllExerciseNames());
        List<String> masterList = new ArrayList<>(masterSet);

        ObservableList<String> demoItems = FXCollections.observableArrayList(masterList);
        ComboBox<String> demoCombo = new ComboBox<>(demoItems);
        demoCombo.setEditable(true);
        demoCombo.setPromptText("Search demos...");
        demoCombo.getStyleClass().add("search-field");

        // ======= Observer Pattern =======
        demoCombo.getEditor().textProperty().addListener((obs, oldText, newText) -> {
            List<String> filtered = (newText == null || newText.isEmpty())
                ? masterList
                : masterList.stream()
                    .filter(name -> name.toLowerCase().contains(newText.toLowerCase()))
                    .collect(Collectors.toList());
            demoCombo.setItems(FXCollections.observableArrayList(filtered));
            if (!demoCombo.isShowing()) demoCombo.show();
        });

        HBox searchBox = new HBox(demoCombo);
        searchBox.setAlignment(Pos.CENTER);
        searchBox.setPadding(new Insets(10));
        searchBox.setMaxWidth(400);

        //inline video card (initially hidden link)
        Label videoIcon  = new Label("\u25B6");  // play symbol
        videoIcon.getStyleClass().add("card-icon");
        Label videoTitle = new Label("Select an exercise");
        videoTitle.getStyleClass().add("card-title");
        Hyperlink videoLink = new Hyperlink();
        videoLink.getStyleClass().add("card-link");
        videoLink.setVisible(false);

        VBox videoCard = new VBox(8, videoIcon, videoTitle, videoLink);
        videoCard.getStyleClass().add("card");
        videoCard.setAlignment(Pos.TOP_CENTER);
        videoCard.setPadding(new Insets(10));
        HBox videoBox = new HBox(videoCard);
        videoBox.setAlignment(Pos.CENTER);

        // selection listener updates inline card
        // ======= Observer Pattern =======
        demoCombo.valueProperty().addListener((obs, oldEx, newEx) -> {
            if (newEx == null) return;
            String url = DefaultExercises.getDemoUrl(newEx);
            if (url != null) {
                videoTitle.setText(newEx + " Demo");
                videoLink.setText("Watch on YouTube");
                videoLink.setVisible(true);
                videoLink.setOnAction(e -> {
                    try { Desktop.getDesktop().browse(new URI(url)); }
                    catch (Exception ex) { ex.printStackTrace(); }
                });
            } else {
                videoTitle.setText("No demo available");
                videoLink.setVisible(false);
            }
        });

        // Additional Resources 
        Label addLabel = new Label("Additional Resources");
        addLabel.setId("sectionLabel");

        Label icon1  = new Label("\u2139");
        icon1.getStyleClass().add("card-icon");
        Label title1 = new Label("Nutrition Article");
        title1.getStyleClass().add("card-title");
        Label desc1  = new Label("Article description of nutrition");
        desc1.getStyleClass().add("card-desc");
        Button link1  = new Button("Read Article");
        link1.getStyleClass().add("card-link");
        String nutUrl = DefaultExercises.getArticleUrl("Nutrition Article");
        link1.setOnAction(e -> {
            try { Desktop.getDesktop().browse(new URI(nutUrl)); }
            catch(Exception ex){ ex.printStackTrace(); }
        });
        VBox card1 = new VBox(8, icon1, title1, desc1, link1);
        card1.getStyleClass().add("card");
        card1.setPadding(new Insets(10));

        Label icon2  = new Label("\u23F1");
        icon2.getStyleClass().add("card-icon");
        Label title2 = new Label("Rest Time Article");
        title2.getStyleClass().add("card-title");
        Label desc2  = new Label("Article description for rest time");
        desc2.getStyleClass().add("card-desc");
        Button link2  = new Button("Read Article");
        link2.getStyleClass().add("card-link");
        String restUrl = DefaultExercises.getArticleUrl("Rest Time Article");
        link2.setOnAction(e -> {
            try { Desktop.getDesktop().browse(new URI(restUrl)); }
            catch(Exception ex){ ex.printStackTrace(); }
        });
        VBox card2 = new VBox(8, icon2, title2, desc2, link2);
        card2.getStyleClass().add("card");
        card2.setPadding(new Insets(10));

        HBox cardsBox = new HBox(20, card1, card2);
        cardsBox.setAlignment(Pos.CENTER);
        cardsBox.setPadding(new Insets(10));

        // assemble center 
        VBox centerBox = new VBox(20,
            demosLabel,
            searchBox,
            videoBox,
            addLabel,
            cardsBox
        );
        centerBox.setPadding(new Insets(30));
        centerBox.setAlignment(Pos.TOP_CENTER);
        root.setCenter(centerBox);

        // nav handlers
        logBtn.setOnAction(e -> new LogWorkoutView().start(primaryStage));
        historyBtn.setOnAction(e -> new HistoryView().start(primaryStage));

        Scene scene = new Scene(root, 800, 700);
        scene.getStylesheets().add(
            getClass().getResource("css/style.css").toExternalForm()
        );
        primaryStage.setTitle("IronTrack – Resources");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
