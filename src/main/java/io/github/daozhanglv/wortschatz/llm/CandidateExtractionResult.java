package io.github.daozhanglv.wortschatz.llm;

import java.util.List;

public record CandidateExtractionResult(
        List<CandidateWord> candidates
) {
}
