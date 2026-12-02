package io.github.daozhanglv.wortschatz.llm;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class VocabularyExtractorTest {
    VocabularyExtractor vocabularyExtractor = new VocabularyExtractor(
            new DeepSeekClient(RestClient.builder(), new DeepSeekProperties("https://api.deepseek.com", "deepseek-chat", "test-key")),
            new CandidateWordParser(JsonMapper.builder().build())
    );

    @Test
    void rejectsBlankText() {
        assertThrows(IllegalArgumentException.class, () -> vocabularyExtractor.extract(null));
        assertThrows(IllegalArgumentException.class, () -> vocabularyExtractor.extract("   "));
    }

    @Test
    void rejectsTextExceedingMaxLength() {
        assertThrows(IllegalArgumentException.class, () -> vocabularyExtractor.extract("a".repeat(VocabularyExtractor.MAX_INPUT_LENGTH + 1)));
    }
}
