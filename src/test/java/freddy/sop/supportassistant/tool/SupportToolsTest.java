package freddy.sop.supportassistant.tool;

import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SupportToolsTest {

    private final FakeContentRetriever contentRetriever = new FakeContentRetriever();
    private final SupportTools supportTools = new SupportTools(contentRetriever);

    @Test
    void getFaqAnswerReturnsRetrievedSegmentText() {
        contentRetriever.contents = List.of(
                Content.from("Reset your password from the login page."),
                Content.from("Use account settings to update your email.")
        );

        String answer = supportTools.getFaqAnswer("How do I reset my password?");

        assertThat(contentRetriever.query).isEqualTo(Query.from("How do I reset my password?"));
        assertThat(answer).isEqualTo("Reset your password from the login page."
                + System.lineSeparator() + System.lineSeparator()
                + "Use account settings to update your email.");
    }

    @Test
    void getFaqAnswerReturnsFallbackWhenNoContentMatches() {
        contentRetriever.contents = List.of();

        assertThat(supportTools.getFaqAnswer("Unknown")).isEqualTo("No matching FAQ entry was found.");
    }

    @Test
    void createSupportTicketReturnsTicketConfirmation() {
        String response = supportTools.createSupportTicket("Cannot log in");

        assertThat(response)
                .startsWith("Created support ticket SUP-")
                .endsWith(" for issue: Cannot log in");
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
}
