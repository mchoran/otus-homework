package ru.otus.java.pro.hw07.processor;

import ru.otus.java.pro.hw07.model.Message;

public interface Processor {

    Message process(Message message);
}
