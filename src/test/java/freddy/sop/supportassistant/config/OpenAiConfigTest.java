package freddy.sop.supportassistant.config;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import freddy.sop.supportassistant.llm.SupportAssistantAiService;
import freddy.sop.supportassistant.tool.SupportTools;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OpenAiConfigTest {

    private final OpenAiConfig config = new OpenAiConfig();

    @Test
    void chatModelCreatesOpenAiChatModelFromProperties() {
        ChatModel chatModel = config.chatModel(new OpenAiProperties(
                "test-key",
                "gpt-test",
                0.1,
                1
        ));

        assertThat(chatModel).isNotNull();
    }

    @Test
    void supportAssistantAiServiceRegistersSupportTools() {
        ChatModel chatModel = config.chatModel(new OpenAiProperties(
                "test-key",
                "gpt-test",
                null,
                null
        ));
        SupportTools supportTools = new SupportTools(new StaticContentRetriever());

        SupportAssistantAiService aiService = config.supportAssistantAiService(chatModel, supportTools);

        assertThat(aiService).isNotNull();
    }

    private static class StaticContentRetriever implements ContentRetriever {

        @Override
        public List<Content> retrieve(Query query) {
            return List.of(Content.from("FAQ answer"));
        }
    }
}
