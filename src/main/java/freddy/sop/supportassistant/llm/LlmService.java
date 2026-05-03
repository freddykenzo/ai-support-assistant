package freddy.sop.supportassistant.llm;

import freddy.sop.supportassistant.domain.ChatContext;

public interface LlmService {

    String generateAnswer(ChatContext context);
}
