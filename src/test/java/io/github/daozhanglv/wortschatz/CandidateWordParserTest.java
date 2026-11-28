package io.github.daozhanglv.wortschatz;

import io.github.daozhanglv.wortschatz.llm.CandidateExtractionResult;
import io.github.daozhanglv.wortschatz.llm.CandidateWord;
import io.github.daozhanglv.wortschatz.llm.CandidateWordParser;
import io.github.daozhanglv.wortschatz.word.Gender;
import io.github.daozhanglv.wortschatz.word.PartOfSpeech;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

class CandidateWordParserTest {

    private final CandidateWordParser parser =
            new CandidateWordParser(JsonMapper.builder().build());

    @Test
    void rejectsMalformedJson() {
        String badJson = "{not valid json";
        assertThrows(IllegalArgumentException.class, () -> parser.parse(badJson));
    }

    @Test
    void parsesValidCandidates() {
        String validJson = """
                {
                  "candidates": [
                    {
                      "lemma": "Mietrecht",
                      "partOfSpeech": "NOUN",
                      "gender": "DAS",
                      "plural": null,
                      "meaning": "tenancy law",
                      "exampleSentence": "Das deutsche Mietrecht gilt als mieterfreundlich."
                    },
                    {
                      "lemma": "mieterfreundlich",
                      "partOfSpeech": "ADJECTIVE",
                      "gender": null,
                      "plural": null,
                      "meaning": "tenant-friendly",
                      "exampleSentence": "Das deutsche Mietrecht gilt als mieterfreundlich."
                    }
                  ]
                }
                """;

        CandidateExtractionResult result = parser.parse(validJson);

        assertEquals(2, result.candidates().size());
        CandidateWord first = result.candidates().get(0);
        assertEquals("Mietrecht", first.lemma());
        assertEquals(PartOfSpeech.NOUN, first.partOfSpeech());
        assertEquals(Gender.DAS, first.gender());

        CandidateWord second = result.candidates().get(1);
        assertEquals("mieterfreundlich", second.lemma());
        assertEquals(PartOfSpeech.ADJECTIVE, second.partOfSpeech());
        assertNull(second.gender());
    }

    @Test
    void normalizesCanonicalKey() {
        CandidateWord word1 = new CandidateWord(
                "  Mietrecht ", PartOfSpeech.NOUN, Gender.DAS, null, "tenancy law", "Example."
        );
        CandidateWord word2 = new CandidateWord(
                "mietrecht", PartOfSpeech.NOUN, Gender.DAS, null, "tenancy law", "Example."
        );
        assertEquals(word1.canonicalKey(), word2.canonicalKey());

        CandidateWord verb = new CandidateWord(
                "essen", PartOfSpeech.VERB, null, null, "to eat", "Wir essen zusammen."
        );
        CandidateWord noun = new CandidateWord(
                "Essen", PartOfSpeech.NOUN, Gender.DAS, null, "food", "Das Essen ist fertig."
        );
        assertNotEquals(verb.canonicalKey(), noun.canonicalKey());
    }

    @Test
    void rejectsMissingRequiredFields() {
        String missingCandidates = "{}";
        assertThrows(IllegalArgumentException.class, () -> parser.parse(missingCandidates));

        String nounWithoutGender = """
                {
                  "candidates": [
                    {
                      "lemma": "Mietrecht",
                      "partOfSpeech": "NOUN",
                      "gender": null,
                      "plural": null,
                      "meaning": "tenancy law",
                      "exampleSentence": "Das deutsche Mietrecht gilt als mieterfreundlich."
                    }
                  ]
                }
                """;
        assertThrows(IllegalArgumentException.class, () -> parser.parse(nounWithoutGender));
    }
}