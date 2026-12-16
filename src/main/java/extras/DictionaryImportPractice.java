package extras;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class DictionaryImportPractice {


    public static void main(String[] args) throws IOException {
        String json = """
                    {
                        "word" : "curious",
                        "lang_code" : "en",
                        "pos" : "adjective",
                        "senses" : [ { "glosses" : ["Eager to learn or know more.","Inqusitive"] } 
                                    ]
                    }
                """;

        ObjectMapper mapper = new ObjectMapper();
        Path dictionaryDataPath = Path.of("C:/Users/morana/Desktop/Java/dictionary/raw-wiktextract-data.jsonl");
        int totalRecord = 0;
        int englishEntries = 0;
        try(BufferedReader reader = Files.newBufferedReader(dictionaryDataPath, StandardCharsets.UTF_8)){
            String line;
            while( englishEntries < 3 && totalRecord < 10000 && (line = reader.readLine()) != null){
                JsonNode node = mapper.readTree(line);
                if(node.path("lang_code").asText().equals("en")){
                    englishEntries++;
                    //nested loop on senses
                    System.out.println(node.path("word").asText());
                    System.out.println("Glosses : ");
                    for(JsonNode senses : node.path("senses")){
                        for(JsonNode glosse: senses.path("glosses")){
                            System.out.println("    " + glosse.asText());
                        }
                    }
                }
                totalRecord++;
            }
        }

        System.out.println("total entries searched: " + totalRecord);
    }

}
