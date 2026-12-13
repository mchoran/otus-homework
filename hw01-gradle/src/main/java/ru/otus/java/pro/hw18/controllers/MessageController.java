package ru.otus.java.pro.hw18.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.support.GenericMessage;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;
import ru.otus.java.pro.hw18.domain.ChatMessage;
import ru.otus.java.pro.hw18.service.ChatService;
import ru.otus.java.pro.hw18.service.OutgoingMessage;

@Controller
public class MessageController {

    private static final Logger logger = LoggerFactory.getLogger(MessageController.class);
    private static final String TOPIC_TEMPLATE = "/topic/response.";

    private final SimpMessagingTemplate template;
    private final ChatService chatService;

    public MessageController(SimpMessagingTemplate template, ChatService chatService) {
        this.template = template;
        this.chatService = chatService;
    }

    @MessageMapping("/message.{roomId}")
    public void getMessage(@DestinationVariable("roomId") String roomId, ChatMessage message) {
        if (ChatService.MIRROR_ROOM_ID.equals(roomId)) {
            logger.info("rejected message for room {}", roomId);
            return;
        }
        logger.info("get message:{}, roomId:{}", message, roomId);
        chatService.accept(roomId, message.messageStr())
                .subscribe(
                        this::publish,
                        error -> logger.error("failed to save message for room {}", roomId, error));
    }

    @EventListener
    public void handleSessionSubscribeEvent(SessionSubscribeEvent event) {
        GenericMessage<?> genericMessage = (GenericMessage<?>) event.getMessage();
        String destination = (String) genericMessage.getHeaders().get("simpDestination");
        if (destination == null) {
            throw new ChatException("Can not get simpDestination header");
        }
        if (!destination.contains("/user/") || !destination.contains(TOPIC_TEMPLATE)) {
            return;
        }
        String roomId = parseRoomId(destination);
        if (event.getUser() == null) {
            return;
        }
        String userName = event.getUser().getName();
        logger.info("subscription for roomId:{}, user:{}", roomId, userName);
        chatService.history(roomId)
                .doOnError(error -> logger.error("getting messages for roomId:{} failed", roomId, error))
                .subscribe(text -> template.convertAndSendToUser(userName, topic(roomId), new ChatMessage(text)));
    }

    private void publish(OutgoingMessage outgoing) {
        template.convertAndSend(topic(outgoing.roomId()), new ChatMessage(outgoing.text()));
        template.convertAndSend(
                topic(ChatService.MIRROR_ROOM_ID), new ChatMessage(outgoing.mirrorText()));
        logger.info("message sent to room {} and {}", outgoing.roomId(), ChatService.MIRROR_ROOM_ID);
    }

    private static String topic(String roomId) {
        return TOPIC_TEMPLATE + roomId;
    }

    private static String parseRoomId(String destination) {
        int index = destination.lastIndexOf(TOPIC_TEMPLATE);
        if (index < 0) {
            throw new ChatException("Can not get roomId");
        }
        return destination.substring(index + TOPIC_TEMPLATE.length());
    }
}
