package ru.otus.java.pro.hw18.service;

import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.java.pro.hw18.domain.MessageEntity;
import ru.otus.java.pro.hw18.repository.MessageRepository;

@Service
public class ChatService {

    public static final String MIRROR_ROOM_ID = "1408";

    private final MessageRepository messageRepository;

    public ChatService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    public Mono<OutgoingMessage> accept(String roomId, String messageText) {
        if (MIRROR_ROOM_ID.equals(roomId) || messageText == null || messageText.isBlank()) {
            return Mono.empty();
        }
        String escaped = HtmlUtils.htmlEscape(messageText.trim());
        return messageRepository.save(new MessageEntity(null, roomId, escaped))
                .map(saved -> new OutgoingMessage(roomId, escaped, formatMirror(roomId, escaped)));
    }

    public Flux<String> history(String roomId) {
        if (MIRROR_ROOM_ID.equals(roomId)) {
            return messageRepository.findByRoomIdNot(MIRROR_ROOM_ID)
                    .map(message -> formatMirror(message.roomId(), message.msgText()));
        }
        return messageRepository.findByRoomId(roomId).map(MessageEntity::msgText);
    }

    public static String formatMirror(String roomId, String text) {
        return "[" + roomId + "] " + text;
    }
}
