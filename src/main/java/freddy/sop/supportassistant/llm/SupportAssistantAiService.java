package freddy.sop.supportassistant.llm;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface SupportAssistantAiService {

    @SystemMessage("""
            You are a helpful support assistant. Answer clearly and concisely.
            Use retrieved context when it is provided, and say when you do not know.
            Use available tools to look up FAQ answers or create support tickets when helpful.
            """)
    @UserMessage("""
            Conversation history:
            {{history}}

            Retrieved context:
            {{retrievedContext}}

            User question:
            {{question}}
            """)
    String answer(
            @V("question") String question,
            @V("history") String history,
            @V("retrievedContext") String retrievedContext
    );
}
