package freddy.sop.supportassistant.config;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import freddy.sop.supportassistant.llm.SupportAssistantAiService;
import freddy.sop.supportassistant.tool.SupportTools;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(OpenAiProperties.class)
public class OpenAiConfig {

    @Bean
    ChatModel chatModel(OpenAiProperties properties) {
        OpenAiChatModel.OpenAiChatModelBuilder builder = OpenAiChatModel.builder()
                .apiKey(properties.apiKeyOrThrow())
                .modelName(properties.modelOrDefault());

        if (properties.temperature() != null) {
            builder.temperature(properties.temperature());
        }

        if (properties.maxRetries() != null) {
            builder.maxRetries(properties.maxRetries());
        }

        return builder.build();
    }

    @Bean
    SupportAssistantAiService supportAssistantAiService(ChatModel chatModel, SupportTools supportTools) {
        return AiServices.builder(SupportAssistantAiService.class)
                .chatModel(chatModel)
                .tools(supportTools)
                .build();
    }
}
