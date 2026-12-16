package dev.lessoteric;


import dev.lessoteric.utils.DictionaryUtils;
import javafx.application.Application;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;

import java.sql.SQLException;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import static com.fasterxml.jackson.databind.type.LogicalType.Map;

public class DictionaryApplication extends Application {
    private static ObservableList<String> input;

    //lets override the start method
    @Override
    public void start(Stage stage) {
        System.out.println("Dictionary application started.");

        Label dictionaryLabel = new Label("Lessoteric Dictionary");

        //lets add a single line input for word
        TextField wordToSearch = new TextField();


        //handler for wordToSearchTextField
        wordToSearch.setPromptText("Enter a word.");

        //button
        Button searchButton = new Button("Search 🔍");

        //scorllPane
        Label searchedLabel = new Label();
        searchedLabel.setWrapText(true);


        ScrollPane resultsScrollPane = new ScrollPane(searchedLabel);
        resultsScrollPane.setFitToWidth(true);
        wordToSearch.setOnAction(event -> {
            searchButton.fire();
        });

        //handler
        searchButton.setOnAction((e) -> {
            String toSearch = wordToSearch.getText();
            try {
                DictionaryUtils.DbResults dbResults = DictionaryUtils.search(toSearch);
                StringBuilder results = new StringBuilder();
                results.append("\n\nMeanings\n");
                results.append(dbResults.meaning().stream().map(x -> x.get("text").toString()).collect(Collectors.joining(System.lineSeparator())));
                results.append("\n\nTranslations\n");
                results.append(dbResults.translation().stream().map(x -> x.get("translated_word").toString()).collect(Collectors.joining(System.lineSeparator())));
                results.append("\n\nRelations\n");
                results.append(dbResults.relation().stream().map(x -> x.get("related_word").toString()).collect(Collectors.joining(System.lineSeparator())));
                results.append("\n\nSynonyms & Antonyms\n");
                results.append(dbResults.senseRelation().stream().map(x -> x.get("related_word").toString()).collect(Collectors.joining(System.lineSeparator())));


                searchedLabel.setText(results.toString());
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        });

        //vobx
        VBox vBox = new VBox(dictionaryLabel, wordToSearch, searchButton, resultsScrollPane);
        vBox.setSpacing(3);
        vBox.setAlignment(Pos.TOP_CENTER);

        StackPane stackPane = new StackPane(vBox);


        Scene scene = new Scene(stackPane, 720, 540);
        stage.setScene(scene);
        stage.setTitle("Lessoteric Dictionary");
        stage.show();
    }

    public static void main(String[] args) {
        System.out.println("Application main method called");
        launch(args);
    }
}