package freddy.sop.supportassistant.controller;

import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import freddy.sop.supportassistant.domain.ChatContext;
import freddy.sop.supportassistant.llm.LlmService;
import freddy.sop.supportassistant.memory.InMemoryMemoryService;
import freddy.sop.supportassistant.service.ChatService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ChatControllerIntegrationTest {

    private MockMvc mockMvc;
    private CapturingContentRetriever contentRetriever;
    private CapturingLlmService llmService;

    @BeforeEach
    void setUp() {
        contentRetriever = new CapturingContentRetriever();
        llmService = new CapturingLlmService();
        InMemoryMemoryService memoryService = new InMemoryMemoryService(
                dev.langchain4j.memory.chat.MessageWindowChatMemory.builder()
                        .id("integration-test")
                        .maxMessages(10)
                        .build()
        );
        ChatService chatService = new ChatService(contentRetriever, memoryService, llmService);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(new ChatController(chatService))
                .setValidator(validator)
                .build();
    }

    @Test
    void askEndpointRetrievesContextAndReturnsAssistantAnswer() throws Exception {
        contentRetriever.contents = List.of(Content.from("Password reset FAQ"));
        llmService.answer = "Click Forgot Password.";

        mockMvc.perform(post("/ask")
                        .contentType("application/json")
                        .content("{\"question\":\"How do I reset my password?\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string("Click Forgot Password."));

        assertThat(contentRetriever.query).isEqualTo(Query.from("How do I reset my password?"));
        assertThat(llmService.context).isEqualTo(new ChatContext(
                "How do I reset my password?",
                List.of(),
                "Password reset FAQ"
        ));
    }

    @Test
    void askEndpointRejectsBlankQuestion() throws Exception {
        mockMvc.perform(post("/ask")
                        .contentType("application/json")
                        .content("{\"question\":\" \"}"))
                .andExpect(status().isBadRequest());
    }

    static class CapturingContentRetriever implements ContentRetriever {

        private List<Content> contents = List.of();
        private Query query;

        @Override
        public List<Content> retrieve(Query query) {
            this.query = query;
            return contents;
        }
    }

    static class CapturingLlmService implements LlmService {

        private ChatContext context;
        private String answer;

        @Override
        public String generateAnswer(ChatContext context) {
            this.context = context;
            return answer;
        }
    }
}
