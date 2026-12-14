package ru.otus.java.pro.hw07.processor;

import ru.otus.java.pro.hw07.model.Message;

public class ProcessorUpperField10 implements Processor {

    @Override
    public Message process(Message message) {
        String field10 = message.getField10();
        String upper = field10 == null ? null : field10.toUpperCase();
        return message.toBuilder().field10(upper).build();
    }
}
