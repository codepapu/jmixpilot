package com.codepapu.jmixpilot.ai;

import io.jmix.aitools.ChatClientFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * Treats Spring AI as unconfigured when the LLM API key is blank.
 * <p>
 * Spring AI may still expose a {@code ChatClient.Builder} with an empty key;
 * without this gate AI Tools would enable the composer and fail on send.
 * With {@code isConfigured() == false}, the hub disables input and shows the
 * JmixCopilot unavailable message.
 *
 * @author code.papu
 */
@Primary
@Component("jpilot_KeyGatedChatClientFactory")
public class KeyGatedChatClientFactory extends ChatClientFactory {

    private final boolean apiKeyConfigured;

    public KeyGatedChatClientFactory(@Value("${spring.ai.openai.api-key:}") String apiKey) {
        this.apiKeyConfigured = apiKey != null && !apiKey.isBlank();
    }

    @Override
    public boolean isConfigured() {
        return apiKeyConfigured && super.isConfigured();
    }
}
