package ru.otus.java.pro.hw07.processor;

import org.junit.jupiter.api.Test;
import ru.otus.java.pro.hw07.model.Message;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HomeworkProcessorsTest {

    @Test
    void fieldSwapperExchangesField11AndField12() {
        Message message = new Message.Builder(1L)
                .field11("left")
                .field12("right")
                .build();

        Message result = new ProcessorFieldSwapper().process(message);

        assertEquals("right", result.getField11());
        assertEquals("left", result.getField12());
        assertEquals("left", message.getField11());
        assertEquals("right", message.getField12());
    }

    @Test
    void evenSecondProcessorThrowsOnlyWhenSecondIsEven() {
        Message message = new Message.Builder(1L).field9("field9").build();
        Processor even = new ProcessorEvenSecondException(() -> true);
        Processor odd = new ProcessorEvenSecondException(() -> false);

        assertThrows(EvenSecondException.class, () -> even.process(message));
        assertSame(message, odd.process(message));
    }
}
