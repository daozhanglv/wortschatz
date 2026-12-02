package io.github.daozhanglv.wortschatz.llm;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

record ChatCompletionRequest(
        String model,
        List<ChatMessage> messages,
        @JsonProperty("response_format")
        @JsonInclude(JsonInclude.Include.NON_NULL)
        ResponseFormat responseFormat
) {
    ChatCompletionRequest(String model, List<ChatMessage> messages) {
        this(model, messages, null);
    }

    record ResponseFormat(
            String type
    ) {
    }
}