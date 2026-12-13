package ru.otus.java.pro.hw15;

/**
 * Очередь из двух потоков. Действие выполняется только на своём ходе, затем ход передаётся другому.
 */
public class TurnLock {

    private boolean firstThreadTurn = true;

    public synchronized void runTurn(boolean firstThread, Runnable action) throws InterruptedException {
        while (firstThreadTurn != firstThread) {
            wait();
        }
        action.run();
        firstThreadTurn = !firstThreadTurn;
        notifyAll();
    }
}
