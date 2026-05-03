package freddy.sop.supportassistant.config;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ChatMemoryProperties.class)
public class ChatMemoryConfig {

    @Bean
    ChatMemory chatMemory(ChatMemoryProperties properties) {
        return MessageWindowChatMemory.builder()
                .id("ai-support-assistant")
                .maxMessages(properties.maxMessagesOrDefault())
                .build();
    }
}
