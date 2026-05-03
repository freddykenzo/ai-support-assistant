package freddy.sop.supportassistant.tool;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SupportTools {

    private final ContentRetriever contentRetriever;

    @Tool("Retrieves relevant FAQ entries for a customer support question")
    public String getFaqAnswer(
            @P("The customer's support question") String question
    ) {
        System.out.println("Using getFaqAnswer tool");
        String answer = contentRetriever.retrieve(Query.from(question)).stream()
                .map(Content::textSegment)
                .map(textSegment -> textSegment.text())
                .filter(SupportTools::hasText)
                .collect(Collectors.joining(System.lineSeparator() + System.lineSeparator()));

        if (!hasText(answer)) {
            return "No matching FAQ entry was found.";
        }

        return answer;
    }

    @Tool("Creates a support ticket for an issue that cannot be resolved immediately")
    public String createSupportTicket(
            @P("A clear summary of the customer's issue") String issue
    ) {
        System.out.println("Using createSupportTicket tool");
        String ticketId = "SUP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "Created support ticket " + ticketId + " for issue: " + issue;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
