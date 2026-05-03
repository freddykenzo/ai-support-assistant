package freddy.sop.supportassistant.llm;

import freddy.sop.supportassistant.domain.ChatContext;
import freddy.sop.supportassistant.domain.ChatMessage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OpenAiLlmServiceTest {

    private final FakeSupportAssistantAiService assistantAiService = new FakeSupportAssistantAiService();
    private final OpenAiLlmService llmService = new OpenAiLlmService(assistantAiService);

    @Test
    void generateAnswerFormatsHistoryAndRetrievedContext() {
        assistantAiService.answer = "Here is the answer.";
        ChatContext context = new ChatContext(
                "How do I reset my password?",
                List.of(
                        new ChatMessage(ChatMessage.Role.USER, "Hello"),
                        new ChatMessage(ChatMessage.Role.ASSISTANT, "Hi")
                ),
                "Password reset docs"
        );

        String answer = llmService.generateAnswer(context);

        assertThat(answer).isEqualTo("Here is the answer.");
        assertThat(assistantAiService.question).isEqualTo("How do I reset my password?");
        assertThat(assistantAiService.history).isEqualTo("USER: Hello" + System.lineSeparator() + "ASSISTANT: Hi");
        assertThat(assistantAiService.retrievedContext).isEqualTo("Password reset docs");
    }

    @Test
    void generateAnswerUsesFallbackTextForEmptyHistoryAndContext() {
        assistantAiService.answer = "Fallback answer.";
        ChatContext context = new ChatContext("Unknown question", List.of(), " ");

        llmService.generateAnswer(context);

        assertThat(assistantAiService.history).isEqualTo("No previous conversation.");
        assertThat(assistantAiService.retrievedContext).isEqualTo("No retrieved context was found.");
    }

    @Test
    void generateAnswerRejectsBlankResponse() {
        assistantAiService.answer = " ";
        ChatContext context = new ChatContext("Question", List.of(), "");

        assertThatThrownBy(() -> llmService.generateAnswer(context))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("OpenAI response did not include answer content");
    }

    private static class FakeSupportAssistantAiService implements SupportAssistantAiService {

        private String question;
        private String history;
        private String retrievedContext;
        private String answer;

        @Override
        public String answer(String question, String history, String retrievedContext) {
            this.question = question;
            this.history = history;
            this.retrievedContext = retrievedContext;
            return answer;
        }
    }
}
