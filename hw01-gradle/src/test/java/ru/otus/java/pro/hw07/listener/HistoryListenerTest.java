package ru.otus.java.pro.hw07.listener;

import org.junit.jupiter.api.Test;
import ru.otus.java.pro.hw07.model.Message;
import ru.otus.java.pro.hw07.model.ObjectForMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HistoryListenerTest {

    @Test
    void historyKeepsSnapshotWhenOriginalMessageChanges() {
        HistoryListener historyListener = new HistoryListener();

        long id = 100L;
        String data = "33";
        ArrayList<String> field13Data = new ArrayList<>();
        field13Data.add(data);

        ObjectForMessage field13 = new ObjectForMessage();
        field13.setData(field13Data);

        Message message = new Message.Builder(id)
                .field10("field10")
                .field13(field13)
                .build();

        historyListener.onUpdated(message);
        message.getField13().setData(new ArrayList<>());
        field13Data.clear();

        Optional<Message> messageFromHistory = historyListener.findMessageById(id);

        assertTrue(messageFromHistory.isPresent());
        assertEquals(List.of(data), messageFromHistory.orElseThrow().getField13().getData());
    }

    @Test
    void readingHistoryDoesNotExposeStoredList() {
        HistoryListener historyListener = new HistoryListener();
        ObjectForMessage field13 = new ObjectForMessage();
        field13.setData(new ArrayList<>(List.of("a")));

        historyListener.onUpdated(new Message.Builder(7L).field13(field13).build());

        historyListener.findMessageById(7L).orElseThrow().getField13().getData().clear();

        assertEquals(List.of("a"), historyListener.findMessageById(7L).orElseThrow().getField13().getData());
    }
}
