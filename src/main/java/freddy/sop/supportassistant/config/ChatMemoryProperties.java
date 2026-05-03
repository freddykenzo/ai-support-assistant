package freddy.sop.supportassistant.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "chat.memory")
public record ChatMemoryProperties(
        Integer maxMessages
) {

    public int maxMessagesOrDefault() {
        return maxMessages != null && maxMessages > 0 ? maxMessages : 20;
    }
}
