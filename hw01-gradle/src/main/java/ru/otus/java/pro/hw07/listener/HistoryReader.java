package ru.otus.java.pro.hw07.listener;

import ru.otus.java.pro.hw07.model.Message;

import java.util.Optional;

public interface HistoryReader {

    Optional<Message> findMessageById(long id);
}
