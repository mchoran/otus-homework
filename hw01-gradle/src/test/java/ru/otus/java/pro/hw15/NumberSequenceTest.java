package ru.otus.java.pro.hw15;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NumberSequenceTest {

    @Test
    void counterGoesUpToMaxThenDownToMinAndUpAgain() {
        NumberCounter counter = new NumberCounter(1, 10);
        List<Integer> values = new ArrayList<>();
        for (int i = 0; i < 22; i++) {
            values.add(counter.current());
            counter.advance();
        }

        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1, 2, 3, 4), values);
    }

    @Test
    void threadsAlternateAndFirstThreadStarts() throws Exception {
        TurnLock lock = new TurnLock();
        List<String> order = new CopyOnWriteArrayList<>();
        List<Integer> firstNumbers = new CopyOnWriteArrayList<>();
        List<Integer> secondNumbers = new CopyOnWriteArrayList<>();

        Thread first = new Thread(() -> print(lock, true, 22, order, firstNumbers));
        Thread second = new Thread(() -> print(lock, false, 21, order, secondNumbers));
        first.start();
        second.start();
        first.join();
        second.join();

        assertEquals(43, order.size());
        assertEquals("Поток 1", order.get(0));
        for (int i = 0; i < order.size(); i++) {
            assertEquals(i % 2 == 0 ? "Поток 1" : "Поток 2", order.get(i));
        }
        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1, 2, 3, 4), firstNumbers);
        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1, 2, 3), secondNumbers);
    }

    private static void print(
            TurnLock lock,
            boolean firstThread,
            int steps,
            List<String> order,
            List<Integer> numbers) {
        NumberCounter counter = new NumberCounter(1, 10);
        String name = firstThread ? "Поток 1" : "Поток 2";
        try {
            for (int step = 0; step < steps; step++) {
                lock.runTurn(firstThread, () -> {
                    order.add(name);
                    numbers.add(counter.current());
                    counter.advance();
                });
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }
}
