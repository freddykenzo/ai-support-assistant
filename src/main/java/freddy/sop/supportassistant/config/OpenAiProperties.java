package freddy.sop.supportassistant.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "openai")
public record OpenAiProperties(
        String apiKey,
        String model,
        Double temperature,
        Integer maxRetries
) {

    public String modelOrDefault() {
        return hasText(model) ? model : "gpt-4.1-mini";
    }

    public String apiKeyOrThrow() {
        String configuredApiKey = hasText(apiKey) ? apiKey : System.getenv("OPENAI_API_KEY");

        if (!hasText(configuredApiKey)) {
            throw new IllegalStateException("OpenAI API key is required. Set openai.api-key or OPENAI_API_KEY.");
        }

        return configuredApiKey;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
