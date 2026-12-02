package io.github.daozhanglv.wortschatz.llm;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class VocabularyExtractorIT {
    DeepSeekClient client = new DeepSeekClient(RestClient.builder(), new DeepSeekProperties("https://api.deepseek.com",
            "deepseek-chat", System.getenv("DEEPSEEK_API_KEY")));
    VocabularyExtractor extractor = new VocabularyExtractor(
            client,
            new CandidateWordParser(JsonMapper.builder().build())
    );

    @Test
    void extractsCandidatesFromText02() throws IOException {
        String article = Files.readString(Path.of("evaluation/local/text-02.txt"));

        CandidateExtractionResult result = extractor.extract(article);

        assertFalse(result.candidates().isEmpty());
        for (CandidateWord word : result.candidates()) {
            System.out.println(word);
            assertTrue(article.contains(word.exampleSentence()), "Not verbatim: " + word.exampleSentence());
        }
    }
}
