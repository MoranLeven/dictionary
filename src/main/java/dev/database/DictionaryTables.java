package dev.database;

import dev.lessoteric.utils.DictionaryUtils;

import javax.imageio.stream.ImageInputStream;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DictionaryTables {

    public void createTables() throws SQLException {
        Path dbFilePath = Path.of("C:\\Users\\morana\\Desktop\\Java\\dictionary\\src\\main\\resources\\databasefile\\dictionary.db");
        try (
                Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFilePath);
                Statement statement = conn.createStatement();
        ) {
            //Entries table
            String entriesTableCreateStmt = """
                    
                    CREATE TABLE IF NOT EXISTS entries(
                        id INTEGER PRIMARY KEY,
                        word TEXT NOT NULL,
                        lookup_key TEXT NOT NULL,
                        part_of_speech TEXT,
                        source TEXT
                    )
                    """;

            //Senses table
            String sensesTableCreateStmt = """
                    CREATE TABLE IF NOT EXISTS senses(
                        id INTEGER PRIMARY KEY,
                        entry_id INTEGER NOT NULL,
                        position INTEGER NOT NULL,
                        qualifier TEXT,
                        tags_json TEXT,
                    
                        FOREIGN KEY (entry_id) REFERENCES entries(id) ON DELETE CASCADE,
                        UNIQUE(entry_id, id)
                        )
                    """;

            //Glosses table
            String glossesTableCreateStmt = """
                    CREATE TABLE IF NOT EXISTS glosses(
                        id INTEGER PRIMARY KEY,
                        sense_id INTEGER NOT NULL,
                        position INTEGER NOT NULL,
                        text TEXT NOT NULL,
                    
                        FOREIGN KEY (sense_id) REFERENCES senses(id) ON DELETE CASCADE
                        )
                    """;

            //Relations table
            String relationsTableCreateStmt = """
                    CREATE TABLE IF NOT EXISTS  relations(
                        id INTEGER PRIMARY KEY,
                        entry_id INTEGER NOT NULL,
                        sense_id INTEGER ,
                        type TEXT NOT NULL ,
                        related_word TEXT NOT NULL,
                        source TEXT,
                        tags_json TEXT,
                    
                        FOREIGN KEY (entry_id) REFERENCES entries(id) ON DELETE CASCADE,
                        FOREIGN KEY (entry_id, sense_id) REFERENCES senses(entry_id, id) ON DELETE CASCADE
                    
                        )
                    """;

            //Translations table
            String translationsTableCreateStmt = """
                    CREATE TABLE translations(
                         id INTEGER PRIMARY KEY,
                         entry_id INTEGER NOT NULL,
                         language_code TEXT,
                         language_name TEXT,
                         translated_word TEXT,
                         source_sense TEXT,
                         romanization TEXT,
                         note TEXT,
                         tags_json TEXT,
                         raw_tags_json TEXT,
                    
                         FOREIGN KEY (entry_id) REFERENCES entries(id) ON DELETE CASCADE
                    ) 
                    """;
            //lets create the tables
            statement.execute("PRAGMA foreign_keys = ON");
            statement.executeUpdate(entriesTableCreateStmt);
            System.out.println("entries table created successfully");
            statement.executeUpdate(sensesTableCreateStmt);
            System.out.println("senses table created successfully");
            statement.executeUpdate(glossesTableCreateStmt);
            System.out.println("glosses table created successfully");
            statement.executeUpdate(relationsTableCreateStmt);
            System.out.println("relations table created successfully");
            statement.executeUpdate(translationsTableCreateStmt);
            System.out.println("translations table created successfully");


            //INDEXES on tables

            String entriesTableIndex = "CREATE INDEX IF NOT EXISTS idx_entries_lookup ON entries(lookup_key);";
            String sensesTableIndex = "CREATE INDEX IF NOT EXISTS idx_senses_entry ON senses(entry_id);";
            String glossesTableIndex = "CREATE INDEX IF NOT EXISTS idx_glosses_sense ON glosses(sense_id);";
            String relationsTableIndex = "CREATE INDEX IF NOT EXISTS idx_relations_entry_sense ON relations(entry_id, sense_id);";
            String translationsTableIndex = "CREATE INDEX IF NOT EXISTS idx_translation_entry_language ON translations(entry_id);";

            //lets create the respective indices
            statement.executeUpdate(entriesTableIndex);
            System.out.println("Index created for entries table");
            statement.executeUpdate(sensesTableIndex);
            System.out.println("Index created for senses table");
            statement.executeUpdate(glossesTableIndex);
            System.out.println("Index created for glosses table");
            statement.executeUpdate(relationsTableIndex);
            System.out.println("Index created for relations table");
            statement.executeUpdate(translationsTableIndex);
            System.out.println("Index created for translations table");

            System.out.println("\nTables and Index created successfully.");

        }

        //lets test using main method

    }

    public static void main(String[] args) throws SQLException {
        DictionaryTables dt = new DictionaryTables();
        dt.createTables();
    }
}
