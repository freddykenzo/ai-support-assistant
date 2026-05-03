package freddy.sop.supportassistant.llm;

import freddy.sop.supportassistant.domain.ChatContext;
import freddy.sop.supportassistant.domain.ChatMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OpenAiLlmService implements LlmService {

    private final SupportAssistantAiService assistantAiService;

    @Override
    public String generateAnswer(ChatContext context) {
        String answer = assistantAiService.answer(
                context.question(),
                formatHistory(context),
                fallbackText(context.retrievedContext(), "No retrieved context was found.")
        );

        if (!hasText(answer)) {
            throw new IllegalStateException("OpenAI response did not include answer content.");
        }

        return answer;
    }

    private static String formatHistory(ChatContext context) {
        if (context.history().isEmpty()) {
            return "No previous conversation.";
        }

        StringBuilder history = new StringBuilder();
        for (ChatMessage message : context.history()) {
            history.append(message.role().name())
                    .append(": ")
                    .append(message.content())
                    .append(System.lineSeparator());
        }
        return history.toString().trim();
    }

    private static String fallbackText(String value, String fallback) {
        return hasText(value) ? value : fallback;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
