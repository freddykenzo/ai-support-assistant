package freddy.sop.supportassistant.memory;

import freddy.sop.supportassistant.domain.ChatMessage;

import java.util.List;

public interface MemoryService {

    List<ChatMessage> getConversationHistory();

    void rememberTurn(String question, String answer);
}
