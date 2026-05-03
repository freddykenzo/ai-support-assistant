package freddy.sop.supportassistant.domain;

public record ChatMessage(
        Role role,
        String content
) {

    public enum Role {
        USER,
        ASSISTANT
    }
}
