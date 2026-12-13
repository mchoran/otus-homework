package ru.otus.java.pro.hw15;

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
