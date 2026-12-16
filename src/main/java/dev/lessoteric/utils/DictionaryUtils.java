package dev.lessoteric.utils;

import javafx.application.Platform;

import javax.swing.plaf.nimbus.State;
import javax.xml.transform.Result;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class DictionaryUtils {
    private static Path dbPath = Path.of("C:\\Users\\morana\\Desktop\\Java\\dictionary\\src\\main\\resources\\databasefile\\dictionary.db");

    public record DbResults(List<Map<String, Object>> meaning, List<Map<String, Object>> translation,
                            List<Map<String, Object>> relation, List<Map<String, Object>> senseRelation) {
        @Override
        public String toString() {
            return "\n\nMeaning\n" + meaning.stream().map(String::valueOf).collect(Collectors.joining(System.lineSeparator())) +
                    "\n\nTranslations\n" + translation.stream().map(String::valueOf).collect(Collectors.joining(System.lineSeparator())) +
                    "\n\nRelations\n" + relation.stream().map(x -> String.valueOf(x)).collect(Collectors.joining(System.lineSeparator())) +
                    "\n\nSense Relations\n" + senseRelation.stream().map(String::valueOf).collect(Collectors.joining(System.lineSeparator()));
        }
    }

    ;

    public static String validateSearchWord(String toSearch) {
        return toSearch.strip().toLowerCase(Locale.ROOT);
    }

    //search the word
    public static DbResults search(String toSearch) throws SQLException {
        String meaning = "SELECT * FROM entries e JOIN senses s  JOIN glosses g ON s.id = g.sense_id AND e.id = s.entry_id WHERE e.lookup_key = ?;";
        String translation = "select * from entries e join translations t on t.entry_id = e.id where e.lookup_key = ? and t.language_code = 'hi'";
        String relation = "Select * from entries e join relations r on r.entry_id = e.id where e.lookup_key = ?";
        String senseRelation = "select * from entries e join senses s join relations r on r.sense_id = s.id and s.entry_id = e.id where e.lookup_key = ?";
        try (
                Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);

                PreparedStatement preparedStatement = conn.prepareStatement(meaning);
                PreparedStatement translationStatement = conn.prepareStatement(translation);
                PreparedStatement relationStatement = conn.prepareStatement(relation);
                PreparedStatement senseRelationStatement = conn.prepareStatement(senseRelation);

        ) {

            preparedStatement.setString(1, validateSearchWord(toSearch));
            translationStatement.setString(1, validateSearchWord(toSearch));
            relationStatement.setString(1, validateSearchWord(toSearch));
            senseRelationStatement.setString(1, validateSearchWord(toSearch));

            ResultSet dbResultsMeanings = preparedStatement.executeQuery();
            ResultSet dbResultsTranslations = translationStatement.executeQuery();
            ResultSet dbResultsRelations = relationStatement.executeQuery();
            ResultSet dbResultsSenseRelations = senseRelationStatement.executeQuery();

            ResultSetMetaData meaningsMetadata = dbResultsMeanings.getMetaData();
            ResultSetMetaData translationsMetadata = dbResultsTranslations.getMetaData();
            ResultSetMetaData relationsMetadata = dbResultsRelations.getMetaData();
            ResultSetMetaData senseRelationsMetadata = dbResultsSenseRelations.getMetaData();

            int meaningsResCount = meaningsMetadata.getColumnCount();
            int translationsResCount = translationsMetadata.getColumnCount();
            int relationsResCount = relationsMetadata.getColumnCount();
            int senseRelationsResCount = senseRelationsMetadata.getColumnCount();

            List<Map<String, Object>> meaningsList = new ArrayList<>();
            List<Map<String, Object>> translationsList = new ArrayList<>();
            List<Map<String, Object>> relationsList = new ArrayList<>();
            List<Map<String, Object>> senseRelationsList = new ArrayList<>();

            while (dbResultsMeanings.next()) {

                Map<String, Object> meaningsMap = new LinkedHashMap<>();

                for (int i = 1; i <= meaningsResCount; i++) {
                    String column = meaningsMetadata.getColumnLabel(i);
                    meaningsMap.put(column, dbResultsMeanings.getObject(column));
                }
                meaningsList.add(meaningsMap);
            }

            while (dbResultsTranslations.next()) {

                Map<String, Object> translationsMap = new LinkedHashMap<>();
                for (int i = 1; i <= translationsResCount; i++) {
                    String column = translationsMetadata.getColumnLabel(i);
                    translationsMap.put(column, dbResultsTranslations.getObject(column));
                }
                translationsList.add(translationsMap);
            }
            Platform.runLater(()-> System.out.println("asdf"));

            while (dbResultsRelations.next()) {

                Map<String, Object> relationsMap = new LinkedHashMap<>();

                for (int i = 1; i <= relationsResCount; i++) {
                    String column = relationsMetadata.getColumnLabel(i);
                    relationsMap.put(column, dbResultsRelations.getObject(column));
                }
                relationsList.add(relationsMap);
            }


            while (dbResultsSenseRelations.next()) {

                Map<String, Object> senseRelationsMap = new LinkedHashMap<>();

                for (int i = 1; i <= senseRelationsResCount; i++) {
                    String column = senseRelationsMetadata.getColumnLabel(i);
                    senseRelationsMap.put(column, dbResultsSenseRelations.getObject(column));
                }
                senseRelationsList.add(senseRelationsMap);
            }
            return new DbResults(meaningsList, translationsList, relationsList, senseRelationsList);
        }
    }


    public static void main(String[] args) throws SQLException {
        System.out.println(System.lineSeparator());
        DbResults dbResults = search("dictionary");
        dbResults.meaning().stream().forEach(x -> System.out.println(x.get("text")));
        dbResults.translation().stream().forEach(x -> System.out.println(x.get("translated_word")));
        dbResults.relation().stream().forEach(x -> System.out.println(x.get("related_word")));
        dbResults.senseRelation().stream().forEach(x -> System.out.println(x.get("related_word")));
    }

}
