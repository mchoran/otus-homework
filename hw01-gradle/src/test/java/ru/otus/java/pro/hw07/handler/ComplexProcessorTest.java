package ru.otus.java.pro.hw07.handler;

import org.junit.jupiter.api.Test;
import ru.otus.java.pro.hw07.listener.Listener;
import ru.otus.java.pro.hw07.model.Message;
import ru.otus.java.pro.hw07.processor.Processor;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ComplexProcessorTest {

    @Test
    void handleAppliesProcessorsInOrder() {
        Message message = new Message.Builder(1L).field1("start").build();
        List<String> calls = new ArrayList<>();

        Processor first = incoming -> {
            calls.add("first:" + incoming.getField1());
            return incoming.toBuilder().field1("after-first").build();
        };
        Processor second = incoming -> {
            calls.add("second:" + incoming.getField1());
            return incoming.toBuilder().field2("done").build();
        };

        ComplexProcessor processor = new ComplexProcessor(List.of(first, second), exception -> {
            throw new IllegalStateException(exception);
        });

        Message result = processor.handle(message);

        assertEquals(List.of("first:start", "second:after-first"), calls);
        assertEquals("after-first", result.getField1());
        assertEquals("done", result.getField2());
    }

    @Test
    void handleStopsWhenErrorHandlerRethrows() {
        Message message = new Message.Builder(1L).build();
        List<String> calls = new ArrayList<>();

        Processor first = incoming -> {
            calls.add("first");
            throw new RuntimeException("boom");
        };
        Processor second = incoming -> {
            calls.add("second");
            return incoming;
        };

        ComplexProcessor processor = new ComplexProcessor(List.of(first, second), exception -> {
            throw new IllegalStateException(exception.getMessage());
        });

        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> processor.handle(message));

        assertEquals("boom", thrown.getMessage());
        assertEquals(List.of("first"), calls);
    }

    @Test
    void handleContinuesWithPreviousMessageWhenErrorIsSwallowed() {
        Message message = new Message.Builder(1L).field1("kept").build();

        Processor failing = incoming -> {
            throw new RuntimeException("boom");
        };
        Processor next = incoming -> incoming.toBuilder().field2("continued").build();

        ComplexProcessor processor = new ComplexProcessor(List.of(failing, next), exception -> {
        });

        Message result = processor.handle(message);

        assertEquals("kept", result.getField1());
        assertEquals("continued", result.getField2());
    }

    @Test
    void listenersAreNotifiedUntilRemoved() {
        Message message = new Message.Builder(1L).field9("field9").build();
        List<Message> updates = new ArrayList<>();
        Listener listener = updates::add;

        ComplexProcessor processor = new ComplexProcessor(List.of(), exception -> {
        });
        processor.addListener(listener);

        processor.handle(message);
        processor.removeListener(listener);
        processor.handle(message);

        assertEquals(1, updates.size());
        assertSame(message, updates.get(0));
    }
}
