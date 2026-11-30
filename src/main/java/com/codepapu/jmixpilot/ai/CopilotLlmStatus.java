package com.codepapu.jmixpilot.ai;

import io.jmix.aitools.ChatClientFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Readiness of the JmixCopilot LLM provider for UI empty / disabled states.
 * Never exposes key values.
 *
 * @author code.papu
 */
@Component
public class CopilotLlmStatus {

    private final ChatClientFactory chatClientFactory;
    private final String apiKey;

    public CopilotLlmStatus(
            ChatClientFactory chatClientFactory,
            @Value("${spring.ai.openai.api-key:}") String apiKey) {
        this.chatClientFactory = chatClientFactory;
        this.apiKey = apiKey != null ? apiKey : "";
    }

    /**
     * Key present and Spring AI chat client factory is configured.
     */
    public boolean isChatAvailable() {
        return isApiKeyConfigured() && chatClientFactory.isConfigured();
    }

    /**
     * Env / property placeholder resolved to a non-blank key (value never returned).
     */
    public boolean isApiKeyConfigured() {
        return !apiKey.isBlank();
    }
}
