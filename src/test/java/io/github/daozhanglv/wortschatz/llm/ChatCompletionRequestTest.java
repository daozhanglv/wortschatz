package io.github.daozhanglv.wortschatz.llm;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ChatCompletionRequestTest {
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    void omitsResponseFormatWhenNull() {
        ChatCompletionRequest request = new ChatCompletionRequest(
                "deepseek-chat",
                List.of(new ChatMessage("user", "hello"))
        );

        String json = jsonMapper.writeValueAsString(request);

        assertFalse(json.contains("response_format"));
    }

    @Test
    void includesSystemMessageAndJsonMode() {
        ChatCompletionRequest request = new ChatCompletionRequest(
                "deepseek-chat",
                List.of(
                        new ChatMessage("system", "Return JSON."),
                        new ChatMessage("user", "Das Mietrecht")
                ),
                new ChatCompletionRequest.ResponseFormat("json_object")
        );

        String json = jsonMapper.writeValueAsString(request);

        assertTrue(json.contains("\"response_format\":{\"type\":\"json_object\"}"));
        assertTrue(json.contains("\"role\":\"system\""));
        assertTrue(json.contains("\"role\":\"user\""));
    }
}
