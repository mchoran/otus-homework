package ru.otus.java.pro.hw07.listener;

import ru.otus.java.pro.hw07.model.Message;

public class ListenerPrinter implements Listener {

    @Override
    public void onUpdated(Message message) {
        System.out.println("message updated: " + message);
    }
}
