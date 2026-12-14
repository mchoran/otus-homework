package ru.otus.java.pro.hw07.processor;

import ru.otus.java.pro.hw07.model.Message;

public class ProcessorConcatFields implements Processor {

    @Override
    public Message process(Message message) {
        String concatenated = String.valueOf(message.getField1())
                + message.getField2()
                + message.getField3();
        return message.toBuilder().field4(concatenated).build();
    }
}
