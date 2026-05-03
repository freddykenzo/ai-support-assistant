package freddy.sop.supportassistant.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ChatMemoryPropertiesTest {

    @Test
    void maxMessagesOrDefaultUsesConfiguredPositiveValue() {
        ChatMemoryProperties properties = new ChatMemoryProperties(7);

        assertThat(properties.maxMessagesOrDefault()).isEqualTo(7);
    }

    @Test
    void maxMessagesOrDefaultFallsBackForMissingOrInvalidValues() {
        assertThat(new ChatMemoryProperties(null).maxMessagesOrDefault()).isEqualTo(20);
        assertThat(new ChatMemoryProperties(0).maxMessagesOrDefault()).isEqualTo(20);
        assertThat(new ChatMemoryProperties(-1).maxMessagesOrDefault()).isEqualTo(20);
    }
}
