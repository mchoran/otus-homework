package ru.otus.java.pro.hw15;

/*
Два потока печатают 1..10..1..2.. по очереди.
Первым всегда печатает поток 1.

Поток 1: 1 2 3 4 5 6 7 8 9 10 9 8 7 6 5 4 3 2 1 2 3 4
Поток 2: 1 2 3 4 5 6 7 8 9 10 9 8 7 6 5 4 3 2 1 2 3

Запуск: gradlew :hw01-gradle:runHw15
*/
public class App {

    private static final int MIN = 1;
    private static final int MAX = 10;
    private static final int FIRST_STEPS = 22;
    private static final int SECOND_STEPS = 21;

    public static void main(String[] args) throws InterruptedException {
        TurnLock lock = new TurnLock();
        Thread first = new Thread(
                () -> print(lock, true, "Поток 1", FIRST_STEPS),
                "Поток 1");
        Thread second = new Thread(
                () -> print(lock, false, "Поток 2", SECOND_STEPS),
                "Поток 2");

        first.start();
        second.start();
        first.join();
        second.join();
    }

    private static void print(TurnLock lock, boolean firstThread, String name, int steps) {
        NumberCounter counter = new NumberCounter(MIN, MAX);
        try {
            for (int step = 0; step < steps; step++) {
                lock.runTurn(firstThread, () -> {
                    System.out.println(name + ": " + counter.current());
                    counter.advance();
                });
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }
}
