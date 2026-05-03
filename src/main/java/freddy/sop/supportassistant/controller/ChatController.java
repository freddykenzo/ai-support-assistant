package freddy.sop.supportassistant.controller;

import freddy.sop.supportassistant.domain.AskRequest;
import freddy.sop.supportassistant.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(produces = MediaType.TEXT_PLAIN_VALUE)
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping(
            value = "/ask",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public String ask(@Valid @RequestBody AskRequest request) {
        return chatService.ask(request.question());
    }
}
