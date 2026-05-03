package freddy.sop.supportassistant.memory;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.ChatMemory;
import freddy.sop.supportassistant.domain.ChatMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InMemoryMemoryService implements MemoryService {

    private final ChatMemory chatMemory;

    @Override
    public synchronized List<ChatMessage> getConversationHistory() {
        System.out.println("Retrieving conversation history from memory...");
        return chatMemory.messages()
                .stream()
                .map(InMemoryMemoryService::toDomainMessage)
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    public synchronized void rememberTurn(String question, String answer) {
        System.out.println("Saving chat messages to memory...");
        chatMemory.add(UserMessage.from(question));
        chatMemory.add(AiMessage.from(answer));
    }

    private static Optional<ChatMessage> toDomainMessage(dev.langchain4j.data.message.ChatMessage message) {
        if (message instanceof UserMessage userMessage) {
            return Optional.of(new ChatMessage(ChatMessage.Role.USER, userMessage.singleText()));
        }

        if (message instanceof AiMessage aiMessage) {
            return Optional.of(new ChatMessage(ChatMessage.Role.ASSISTANT, aiMessage.text()));
        }

        return Optional.empty();
    }
}
