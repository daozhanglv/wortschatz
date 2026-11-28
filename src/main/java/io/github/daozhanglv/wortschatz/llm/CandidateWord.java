package io.github.daozhanglv.wortschatz.llm;

import io.github.daozhanglv.wortschatz.word.Gender;
import io.github.daozhanglv.wortschatz.word.PartOfSpeech;

import java.util.Locale;

public record CandidateWord(
        String lemma,
        PartOfSpeech partOfSpeech,
        Gender gender,
        String plural,
        String meaning,
        String exampleSentence
) {
    public String canonicalKey() {
        if (lemma == null || lemma.isBlank() || partOfSpeech == null) {
            throw new IllegalStateException("lemma and partOfSpeech are required to build a canonical key");
        }
        return partOfSpeech.name() + ":" + lemma.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
