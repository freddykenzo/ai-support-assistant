package freddy.sop.supportassistant.service;

import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import freddy.sop.supportassistant.domain.ChatContext;
import freddy.sop.supportassistant.domain.ChatMessage;
import freddy.sop.supportassistant.llm.LlmService;
import freddy.sop.supportassistant.memory.MemoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ContentRetriever contentRetriever;
    private final MemoryService memoryService;
    private final LlmService llmService;

    public String ask(String question) {
        String retrievedContext = retrieveContext(question);
        List<ChatMessage> history = memoryService.getConversationHistory();
        ChatContext context = new ChatContext(question, history, retrievedContext);

        String answer = llmService.generateAnswer(context);
        memoryService.rememberTurn(question, answer);

        return answer;
    }

    private String retrieveContext(String question) {
        return contentRetriever.retrieve(Query.from(question)).stream()
                .map(Content::textSegment)
                .map(textSegment -> textSegment.text())
                .filter(ChatService::hasText)
                .collect(Collectors.joining(System.lineSeparator() + System.lineSeparator()));
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
