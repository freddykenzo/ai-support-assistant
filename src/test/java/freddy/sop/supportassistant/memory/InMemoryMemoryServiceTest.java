package freddy.sop.supportassistant.memory;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import freddy.sop.supportassistant.domain.ChatMessage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryMemoryServiceTest {

    private final ChatMemory chatMemory = MessageWindowChatMemory.builder()
            .id("test")
            .maxMessages(10)
            .build();

    private final InMemoryMemoryService memoryService = new InMemoryMemoryService(chatMemory);

    @Test
    void remembersUserAndAssistantMessagesInOrder() {
        memoryService.rememberTurn("How do I reset my password?", "Use Forgot Password.");

        List<ChatMessage> history = memoryService.getConversationHistory();

        assertThat(history).containsExactly(
                new ChatMessage(ChatMessage.Role.USER, "How do I reset my password?"),
                new ChatMessage(ChatMessage.Role.ASSISTANT, "Use Forgot Password.")
        );
    }

    @Test
    void returnsEmptyHistoryBeforeAnyTurns() {
        assertThat(memoryService.getConversationHistory()).isEmpty();
    }
}
