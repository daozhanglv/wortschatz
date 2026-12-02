package io.github.daozhanglv.wortschatz.llm;

import org.springframework.stereotype.Service;

@Service
public class VocabularyExtractor {

    static final int MAX_INPUT_LENGTH = 10_000;

    private static final String SYSTEM_PROMPT = """
            You are a German vocabulary tutor. Extract German words and useful expressions worth learning for a learner who already knows B1 German and is working toward B2.
            Return ONLY a valid JSON object matching this exact schema:
            {
              "candidates": [
                {
                  "lemma": "Voraussetzung",
                  "partOfSpeech": "NOUN",
                  "gender": "DIE",
                  "plural": "Voraussetzungen",
                  "meaning": "requirement",
                  "exampleSentence": "Gute Sprachkenntnisse sind eine wichtige Voraussetzung für das Studium."
                }
              ]
            }
            
            Rules:
            - Output valid JSON only, with the top-level key "candidates" (use an empty list if none fit).
            - "partOfSpeech" must be one of: NOUN, VERB, ADJECTIVE, ADVERB, OTHER.
            - For NOUN, "gender" must be one of: DER, DIE, DAS. For all other parts of speech, "gender" must be null.
            - For NOUN, write "lemma" in singular without the article (e.g. "Voraussetzung", not "die Voraussetzung").
            - For VERB, write "lemma" in the infinitive form. For fixed multiword expressions without a single noun gender, use partOfSpeech "OTHER".
            - For ADJECTIVE, write "lemma" in the base form without comparative or inflected endings (e.g. "teuer", not "teurer").
            - "plural" is the German plural form for nouns when applicable, otherwise null.
            - "meaning" is a concise English translation fitting the article context.
            - "exampleSentence" must be copied verbatim from the input text, without paraphrasing or shortening.
            - Focus on B2-level or domain-specific vocabulary; skip basic A1-B1 everyday words and proper nouns.
            - Do not include duplicate entries.
            """;
    private final DeepSeekClient deepSeekClient;
    private final CandidateWordParser candidateWordParser;

    public VocabularyExtractor(DeepSeekClient deepSeekClient,
                               CandidateWordParser candidateWordParser) {
        this.deepSeekClient = deepSeekClient;
        this.candidateWordParser = candidateWordParser;
    }

    public CandidateExtractionResult extract(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("text must not be blank");
        }
        if (text.length() > MAX_INPUT_LENGTH) {
            throw new IllegalArgumentException("text exceeds maximum length of " + MAX_INPUT_LENGTH);
        }
        String rawJson = deepSeekClient.chatJson(SYSTEM_PROMPT, text);
        return candidateWordParser.parse(rawJson);
    }
}