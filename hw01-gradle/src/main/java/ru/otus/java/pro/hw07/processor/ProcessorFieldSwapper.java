package ru.otus.java.pro.hw07.processor;

import ru.otus.java.pro.hw07.model.Message;

public class ProcessorFieldSwapper implements Processor {

    @Override
    public Message process(Message message) {
        return message.toBuilder()
                .field11(message.getField12())
                .field12(message.getField11())
                .build();
    }
}
