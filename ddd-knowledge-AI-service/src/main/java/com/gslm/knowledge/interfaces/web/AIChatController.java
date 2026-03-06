package com.gslm.knowledge.interfaces.web;

import com.gslm.knowledge.application.command.StartChatCommand;
import com.gslm.knowledge.application.service.AIChatApplicationService;
import com.gslm.knowledge.interfaces.dto.ChatRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai/chat")
@RequiredArgsConstructor
public class AIChatController {

    private final AIChatApplicationService chatService;

    @PostMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chat(@RequestBody ChatRequest request) {
        StartChatCommand command = new StartChatCommand();
        command.setUserId(request.getUserId());
        command.setSceneId(request.getSceneId());
        command.setPrompt(request.getPrompt());
        command.setModelName(request.getModelName());
        command.setUseRag(request.isUseRag());

        return chatService.chat(command);
    }
}
