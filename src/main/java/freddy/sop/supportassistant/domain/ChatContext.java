package freddy.sop.supportassistant.domain;

import java.util.List;

public record ChatContext(
        String question,
        List<ChatMessage> history,
        String retrievedContext
) {
}
