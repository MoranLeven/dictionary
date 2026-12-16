package dev.importer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import javafx.beans.property.adapter.ReadOnlyJavaBeanProperty;

import javax.swing.text.html.Option;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public class Importer {

    private Path dictionarPath;
    private ObjectMapper mapper;

    public Importer(Path path) {
        this.dictionarPath = path;
        mapper = new ObjectMapper();
    }

    public JsonNode getEntry(String line) throws JsonProcessingException {
        JsonNode entry = mapper.readTree(line);
        return entry;
    }

    public Optional<JsonNode> getSenses(JsonNode entry) throws JsonProcessingException {
        if (entry.path("senses") != null) {
            return Optional.of(entry.path("senses"));
        }
        return Optional.empty();
    }

    public Optional<JsonNode> getGloses(JsonNode senses) {
        if (senses.path("glosses") != null) {
            return Optional.of(senses.path("glosses"));
        }
        return Optional.empty();
    }

    public Optional<JsonNode> getTranslations(JsonNode entry) {
        if (entry.path("translations") != null) {
            return Optional.of(entry.path("translations"));
        }
        return Optional.empty();
    }

    public static void addEntriesBatch(JsonNode entry, PreparedStatement entryPreparedStmt, long entryIdCounter) throws SQLException {

        String word = entry.path("word").asText();
        String lookup_key = word.strip().toLowerCase(Locale.ROOT);
        String part_of_speech = entry.path("pos").asText();
        String source = entry.path("source").asText();

        entryPreparedStmt.setLong(1, entryIdCounter);
        entryPreparedStmt.setString(2, word);
        entryPreparedStmt.setString(3, lookup_key);
        entryPreparedStmt.setString(4, part_of_speech);
        entryPreparedStmt.setString(5, source);

        entryPreparedStmt.addBatch();
    }

    public static void addSensesBatch(JsonNode sense, PreparedStatement sensePreparedStmt, long senseIdCounter, int position, long entryIdCounter) throws SQLException {

        String qualifier = sense.path("qualifier").asText();
        String tags_json = sense.path("tags").toString();

        sensePreparedStmt.setLong(1, senseIdCounter);
        sensePreparedStmt.setLong(2, entryIdCounter);
        sensePreparedStmt.setInt(3, position);
        sensePreparedStmt.setString(4, qualifier);
        sensePreparedStmt.setString(5, tags_json);

        sensePreparedStmt.addBatch();

    }

    public static void addGlossesBatch(JsonNode gloss, PreparedStatement glossPreparedStmt, long senseIdCounter, int position) throws SQLException {

        String text = gloss.asText();

        glossPreparedStmt.setLong(1, senseIdCounter);
        glossPreparedStmt.setInt(2, position);
        glossPreparedStmt.setString(3, text);

        glossPreparedStmt.addBatch();
    }

    public static void addRelationsBatch(JsonNode relation, PreparedStatement relationPreparedStmt, long senseIdCounter, long entryIdCounter, String type) throws SQLException {

        String related_word = relation.path("word").asText();
        String source = relation.path("source").asText();
        String tags_json = relation.path("tags").toString();

        relationPreparedStmt.setLong(1, entryIdCounter);
        relationPreparedStmt.setLong(2, senseIdCounter);
        relationPreparedStmt.setString(3, type);
        relationPreparedStmt.setString(4, related_word);
        relationPreparedStmt.setString(5, source);
        relationPreparedStmt.setString(6, tags_json);

        relationPreparedStmt.addBatch();

    }

    public static void addRelationsBatch(JsonNode relation, PreparedStatement relationPreparedStmt, long entryIdCounter, String type) throws SQLException {
        String related_word = relation.path("word").asText();
        String source = relation.path("source").asText();
        String tags_json = relation.path("tags").toString();

        relationPreparedStmt.setLong(1, entryIdCounter);
        relationPreparedStmt.setString(2, type);
        relationPreparedStmt.setString(3, related_word);
        relationPreparedStmt.setString(4, source);
        relationPreparedStmt.setString(5, tags_json);

        relationPreparedStmt.addBatch();
    }

    public static void addTranslationsBatch(JsonNode translation, PreparedStatement translationPreparedStmt, long entryIdCounter) throws SQLException {

        String language_code = translation.path("code").asText();
        String language_name = translation.path("lang").asText();
        String translated_word = translation.path("word").asText();
        String source_sense = translation.path("sense").asText();
        String romanization = translation.path("roman").asText();
        String note = translation.path("note").asText();
        String tags_json = translation.path("tags").toString();
        String raw_tags_json = translation.path("raw_tags").toString();

        translationPreparedStmt.setLong(1, entryIdCounter);
        translationPreparedStmt.setString(2, language_code);
        translationPreparedStmt.setString(3, language_name);
        translationPreparedStmt.setString(4, translated_word);
        translationPreparedStmt.setString(5, source_sense);
        translationPreparedStmt.setString(6, romanization);
        translationPreparedStmt.setString(7, note);
        translationPreparedStmt.setString(8, tags_json);
        translationPreparedStmt.setString(9, raw_tags_json);

        translationPreparedStmt.addBatch();

    }

    public static void main(String[] args) throws IOException, SQLException {
        //accepted translations
        Set<String> acceptedTranslations = new HashSet<>(Set.of("hi", "te", "es"));
        //lets import the stuff directly inside the db
        Path path = Path.of("C:\\Users\\morana\\Desktop\\Java\\dictionary\\raw-wiktextract-data.jsonl");
        Path dbPath = Path.of("C:\\Users\\morana\\Desktop\\Java\\dictionary\\src\\main\\resources\\databasefile\\dictionary.db");
        ObjectMapper mapper = new ObjectMapper();
        String entryStmt = "INSERT INTO entries (id, word, lookup_key, part_of_speech, source) VALUES(?, ?, ?, ?, ?)";
        String senseStmt = "INSERT INTO senses(id, entry_id, position, qualifier, tags_json) VALUES(?, ?, ?, ?, ?)";
        String glossStmt = "INSERT INTO glosses(sense_id, position, text) VALUES(?, ?, ?)";
        String relationStmt = "INSERT INTO relations(entry_id, sense_id, type, related_word, source, tags_json) VALUES(?, ?, ?, ?, ?, ?)";
        String entriesRelationStmt = "INSERT INTO relations(entry_id, type, related_word, source, tags_json) VALUES(?, ?, ?, ?, ?)";
        String translationStmt = "INSERT INTO translations(entry_id, language_code, language_name, translated_word, source_sense, romanization, note, tags_json, raw_tags_json) VALUES (?,?,?,?,?,?,?,?,?)";

        try (
                BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
                Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
                Statement statement = conn.createStatement();
                PreparedStatement entryPreparedStmt = conn.prepareStatement(entryStmt);
                PreparedStatement sensePreparedStmt = conn.prepareStatement(senseStmt);
                PreparedStatement glossPreparedStmt = conn.prepareStatement(glossStmt);
                PreparedStatement relationPreparedStmt = conn.prepareStatement(relationStmt);
                PreparedStatement entryRelationPreparedStmt = conn.prepareStatement(entriesRelationStmt);
                PreparedStatement translationPreparedStmt = conn.prepareStatement(translationStmt);
        ) {
            String line;
            long batchCounter = 0;
            long entryIdCounter = 1;
            long senseIdCounter = 1;


            //important queries
            statement.execute("PRAGMA foreign_keys = ON");
            conn.setAutoCommit(false);

            long startTime = System.nanoTime();
            System.out.println("Starting importing : " + LocalDateTime.now());
            while ((line = reader.readLine()) != null) {
                JsonNode entry = mapper.readTree(line);
                if (entry.path("lang_code").asText().equals("en")) {
                    addEntriesBatch(entry, entryPreparedStmt, entryIdCounter);

                    JsonNode senses = entry.path("senses");
                    JsonNode translations = entry.path("translations");
                    JsonNode entrySynonymRelation = entry.path("synonyms");
                    JsonNode entryAntonymRelation = entry.path("antonyms");

                    int senseLocation = 0;
                    for (JsonNode sense : senses) {
                        //first add entry for individual sense then for its glosses
                        addSensesBatch(sense, sensePreparedStmt, senseIdCounter, senseLocation++, entryIdCounter);

                        JsonNode glosses = sense.path("glosses");
                        JsonNode synonymRelation = sense.path("synonyms");
                        JsonNode antonymRelation = sense.path("antonyms");
                        //add the glosses
                        int glossPosition = 0;
                        for (JsonNode gloss : glosses) {
                            //add entry for gloss in glosses table
                            addGlossesBatch(gloss, glossPreparedStmt, senseIdCounter, glossPosition++);
                        }
                        //add the relation
                        for (JsonNode synonym : synonymRelation) {
                            addRelationsBatch(synonym, relationPreparedStmt, senseIdCounter, entryIdCounter, "synonym");
                            //add entry in relation tables along with the entry id
                        }

                        for (JsonNode antonym : antonymRelation) {
                            //add entry in relation tables along with the entry id
                            addRelationsBatch(antonym, relationPreparedStmt, senseIdCounter, entryIdCounter, "antonym");
                        }
                        senseIdCounter++;
                    }
                    //take care of entry level relations

                    for (JsonNode synonym : entrySynonymRelation) {
                        //add entry in relation tables along with the entry id
                        addRelationsBatch(synonym, entryRelationPreparedStmt, entryIdCounter, "synonym");
                    }

                    for (JsonNode antonym : entryAntonymRelation) {
                        //add entry in relation tables along with the entry id
                        addRelationsBatch(antonym, entryRelationPreparedStmt, entryIdCounter, "antonym");
                    }
//                    for(JsonNode _ : )
                    //take care of translations here
                    for (JsonNode translation : translations) {
                        if (acceptedTranslations.contains(translation.path("code").asText())) {
                            addTranslationsBatch(translation, translationPreparedStmt, entryIdCounter);
                        }
                    }

                    //increment the counters
                    batchCounter++;
                    entryIdCounter++;

                    //if batchCounter >= 5000 reset it and execute all the batches
                    if (batchCounter >= 5000) {
                        //entryPreparedStmt the entries
                        entryPreparedStmt.executeBatch();
                        //sensePreparedStmt the senses
                        sensePreparedStmt.executeBatch();
                        //glossPreparedStmt the glosses
                        glossPreparedStmt.executeBatch();
                        //relationPreparedStmt the relations
                        relationPreparedStmt.executeBatch();
                        entryRelationPreparedStmt.executeBatch();
                        //translationPreparedStmt the translations
                        translationPreparedStmt.executeBatch();

                        conn.commit();

                        //lets clear all the batches

                        entryPreparedStmt.clearBatch();
                        sensePreparedStmt.clearBatch();
                        glossPreparedStmt.clearBatch();
                        relationPreparedStmt.clearBatch();
                        entryRelationPreparedStmt.clearBatch();
                        translationPreparedStmt.clearBatch();

                        //reset the batchCounter
                        batchCounter = 0;

                    }

                }
            }
            System.out.println("Time taken in milis: " + (System.nanoTime() - startTime));
            System.out.println(LocalDateTime.now());

        }

    }
}
