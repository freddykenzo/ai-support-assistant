package freddy.sop.supportassistant.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OpenAiPropertiesTest {

    @Test
    void modelOrDefaultUsesConfiguredModel() {
        OpenAiProperties properties = new OpenAiProperties("key", "gpt-test", 0.2, 2);

        assertThat(properties.modelOrDefault()).isEqualTo("gpt-test");
    }

    @Test
    void modelOrDefaultFallsBackWhenModelIsBlank() {
        OpenAiProperties properties = new OpenAiProperties("key", " ", null, null);

        assertThat(properties.modelOrDefault()).isEqualTo("gpt-4.1-mini");
    }

    @Test
    void apiKeyOrThrowUsesConfiguredKey() {
        OpenAiProperties properties = new OpenAiProperties("configured-key", null, null, null);

        assertThat(properties.apiKeyOrThrow()).isEqualTo("configured-key");
    }

    @Test
    void apiKeyOrThrowRejectsMissingKey() {
        OpenAiProperties properties = new OpenAiProperties(" ", null, null, null);

        assertThatThrownBy(properties::apiKeyOrThrow)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("OpenAI API key is required");
    }
}
