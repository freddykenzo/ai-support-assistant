package freddy.sop.supportassistant.config;

import dev.langchain4j.memory.ChatMemory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ChatMemoryConfigTest {

    private final ChatMemoryConfig config = new ChatMemoryConfig();

    @Test
    void chatMemoryCreatesMessageWindowMemory() {
        ChatMemory chatMemory = config.chatMemory(new ChatMemoryProperties(4));

        assertThat(chatMemory.messages()).isEmpty();
    }
}
