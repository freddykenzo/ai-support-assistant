package freddy.sop.supportassistant.service;

import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import freddy.sop.supportassistant.domain.ChatContext;
import freddy.sop.supportassistant.domain.ChatMessage;
import freddy.sop.supportassistant.llm.LlmService;
import freddy.sop.supportassistant.memory.MemoryService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ChatServiceTest {

    private final FakeContentRetriever contentRetriever = new FakeContentRetriever();
    private final FakeMemoryService memoryService = new FakeMemoryService();
    private final FakeLlmService llmService = new FakeLlmService();
    private final ChatService chatService = new ChatService(contentRetriever, memoryService, llmService);

    @Test
    void askBuildsContextAndStoresTheTurn() {
        String question = "How do I reset my password?";
        String answer = "Use the reset password link.";
        List<ChatMessage> history = List.of(new ChatMessage(ChatMessage.Role.USER, "Hello"));

        contentRetriever.contents = List.of(
                Content.from("Password reset documentation"),
                Content.from("Use Forgot Password on the login page.")
        );
        memoryService.history = history;
        llmService.answer = answer;

        String response = chatService.ask(question);

        assertThat(response).isEqualTo(answer);
        assertThat(contentRetriever.query).isEqualTo(Query.from(question));
        assertThat(llmService.context).isEqualTo(new ChatContext(
                question,
                history,
                "Password reset documentation" + System.lineSeparator() + System.lineSeparator()
                        + "Use Forgot Password on the login page."
        ));
        assertThat(memoryService.rememberedQuestion).isEqualTo(question);
        assertThat(memoryService.rememberedAnswer).isEqualTo(answer);
    }

    private static class FakeContentRetriever implements ContentRetriever {

        private List<Content> contents = List.of();
        private Query query;

        @Override
        public List<Content> retrieve(Query query) {
            this.query = query;
            return contents;
        }
    }

    private static class FakeMemoryService implements MemoryService {

        private List<ChatMessage> history = List.of();
        private String rememberedQuestion;
        private String rememberedAnswer;

        @Override
        public List<ChatMessage> getConversationHistory() {
            return history;
        }

        @Override
        public void rememberTurn(String question, String answer) {
            rememberedQuestion = question;
            rememberedAnswer = answer;
        }
    }

    private static class FakeLlmService implements LlmService {

        private ChatContext context;
        private String answer;

        @Override
        public String generateAnswer(ChatContext context) {
            this.context = context;
            return answer;
        }
    }
}
