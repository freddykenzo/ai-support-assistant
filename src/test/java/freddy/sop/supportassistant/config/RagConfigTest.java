package freddy.sop.supportassistant.config;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RagConfigTest {

    private final RagConfig ragConfig = new RagConfig();
    private final EmbeddingModel embeddingModel = new KeywordEmbeddingModel();

    @Test
    void embeddingStoreIngestsClasspathDocumentAndContentRetrieverFindsRelevantChunks() {
        EmbeddingStore<TextSegment> embeddingStore = ragConfig.embeddingStore(
                embeddingModel,
                "docs/faq.txt",
                80,
                0
        );
        ContentRetriever contentRetriever = ragConfig.contentRetriever(embeddingStore, embeddingModel, 1, 0.1);

        List<Content> contents = contentRetriever.retrieve(Query.from("password help"));

        assertThat(contents)
                .extracting(content -> content.textSegment().text())
                .anyMatch(text -> text.contains("Forgot Password"));
    }

    private static class KeywordEmbeddingModel implements EmbeddingModel {

        @Override
        public Response<List<Embedding>> embedAll(List<TextSegment> textSegments) {
            return Response.from(textSegments.stream()
                    .map(textSegment -> Embedding.from(vectorFor(textSegment.text())))
                    .toList());
        }

        private static float[] vectorFor(String text) {
            String lowerCaseText = text.toLowerCase();
            return new float[]{
                    lowerCaseText.contains("password") ? 1.0f : 0.0f,
                    lowerCaseText.contains("email") ? 1.0f : 0.0f,
                    lowerCaseText.contains("support") ? 1.0f : 0.0f
            };
        }
    }
}
