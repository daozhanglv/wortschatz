package io.github.daozhanglv.wortschatz.llm;

import io.github.daozhanglv.wortschatz.word.PartOfSpeech;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Component
public class CandidateWordParser {
    private final JsonMapper jsonMapper;

    public CandidateWordParser(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public CandidateExtractionResult parse(String rawJson) {
        if (rawJson == null || rawJson.isBlank()) {
            throw new IllegalArgumentException("LLM response must not be blank");
        }

        CandidateExtractionResult result;
        try {
            result = jsonMapper.readValue(rawJson, CandidateExtractionResult.class);
        } catch (JacksonException ex) {
            throw new IllegalArgumentException("Failed to parse candidate words JSON", ex);
        }

        if (result == null || result.candidates() == null) {
            throw new IllegalArgumentException("LLM response must contain a candidates list");
        }

        for (CandidateWord candidate : result.candidates()) {
            if (candidate == null) {
                throw new IllegalArgumentException("Candidate word must not be null");
            }
            if (candidate.lemma() == null || candidate.lemma().isBlank()
                    || candidate.meaning() == null || candidate.meaning().isBlank()
                    || candidate.exampleSentence() == null || candidate.exampleSentence().isBlank()) {
                throw new IllegalArgumentException("Candidate lemma, meaning, and exampleSentence must not be blank");
            }
            if (candidate.partOfSpeech() == null) {
                throw new IllegalArgumentException("Candidate partOfSpeech must not be null");
            }
            if (candidate.partOfSpeech() == PartOfSpeech.NOUN && candidate.gender() == null) {
                throw new IllegalArgumentException("Noun candidate must include gender");
            }
        }

        return result;
    }
}
