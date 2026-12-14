package ru.otus.java.pro.hw18.repository;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import ru.otus.java.pro.hw18.domain.MessageEntity;

public interface MessageRepository extends ReactiveCrudRepository<MessageEntity, Long> {

    @Query("select * from message where room_id = :roomId order by id")
    Flux<MessageEntity> findByRoomId(String roomId);

    @Query("select * from message where room_id <> :roomId order by id")
    Flux<MessageEntity> findByRoomIdNot(String roomId);
}
