package ru.otus.java.pro.hw07.handler;

import ru.otus.java.pro.hw07.listener.Listener;
import ru.otus.java.pro.hw07.model.Message;

public interface Handler {

    Message handle(Message message);

    void addListener(Listener listener);

    void removeListener(Listener listener);
}
