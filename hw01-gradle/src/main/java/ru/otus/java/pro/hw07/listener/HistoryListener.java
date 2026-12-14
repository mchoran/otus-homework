package ru.otus.java.pro.hw07.listener;

import ru.otus.java.pro.hw07.model.Message;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class HistoryListener implements Listener, HistoryReader {

    private final Map<Long, Message> history = new HashMap<>();

    @Override
    public void onUpdated(Message message) {
        history.put(message.getId(), message.copy());
    }

    @Override
    public Optional<Message> findMessageById(long id) {
        Message stored = history.get(id);
        if (stored == null) {
            return Optional.empty();
        }
        return Optional.of(stored.copy());
    }
}
