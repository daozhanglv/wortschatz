package io.github.daozhanglv.wortschatz.llm;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertThrows;

class DeepSeekClientTest {

    @Test
    void rejectsBlankPrompts() {
        DeepSeekClient client = new DeepSeekClient(
                RestClient.builder(),
                new DeepSeekProperties("https://api.deepseek.com", "deepseek-chat", "test-key")
        );

        assertThrows(IllegalArgumentException.class,
                () -> client.chatJson("   ", "Das Mietrecht"));
        assertThrows(IllegalArgumentException.class,
                () -> client.chatJson("return Json", "   "));
        assertThrows(IllegalArgumentException.class,
                () -> client.chat("   "));
    }

    @Test
    void rejectsMissingApiKey() {
        DeepSeekClient client = new DeepSeekClient(
                RestClient.builder(),
                new DeepSeekProperties("https://api.deepseek.com", "deepseek-chat", "")
        );

        assertThrows(IllegalStateException.class,
                () -> client.chat("Das Mietrecht"));
        assertThrows(IllegalStateException.class,
                () -> client.chatJson("Return JSON.", "Das Mietrecht"));
    }
}