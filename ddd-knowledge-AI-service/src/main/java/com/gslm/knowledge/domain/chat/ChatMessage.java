package com.gslm.knowledge.domain.chat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {
    private String role; // user, assistant, system
    private String content;
    private LocalDateTime timestamp;
}
