package ru.otus.java.pro.hw18.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;
import ru.otus.java.pro.hw18.ChatApplication;
import ru.otus.java.pro.hw18.repository.MessageRepository;

@SpringBootTest(classes = ChatApplication.class, properties = {
        "spring.sql.init.mode=never",
        "spring.autoconfigure.exclude="
})
class ChatServiceTest {

    @Autowired
    private ChatService chatService;

    @Autowired
    private MessageRepository messageRepository;

    @BeforeEach
    void clean() {
        messageRepository.deleteAll().block();
    }

    @Test
    void room1408DoesNotStoreMessages() {
        StepVerifier.create(chatService.accept(ChatService.MIRROR_ROOM_ID, "секрет"))
                .verifyComplete();

        StepVerifier.create(chatService.history(ChatService.MIRROR_ROOM_ID))
                .verifyComplete();
        StepVerifier.create(messageRepository.findAll())
                .verifyComplete();
    }

    @Test
    void mirrorRoomHistoryContainsEveryOtherRoom() {
        StepVerifier.create(chatService.accept("1", "первое"))
                .expectNextMatches(message -> message.text().equals("первое")
                        && message.mirrorText().equals("[1] первое"))
                .verifyComplete();
        StepVerifier.create(chatService.accept("2", "<b>второе</b>"))
                .expectNextMatches(message -> message.text().equals("&lt;b&gt;второе&lt;/b&gt;")
                        && message.mirrorText().equals("[2] &lt;b&gt;второе&lt;/b&gt;"))
                .verifyComplete();

        StepVerifier.create(chatService.history("1"))
                .expectNext("первое")
                .verifyComplete();

        StepVerifier.create(chatService.history(ChatService.MIRROR_ROOM_ID))
                .expectNext("[1] первое")
                .expectNext("[2] &lt;b&gt;второе&lt;/b&gt;")
                .verifyComplete();
    }
}
