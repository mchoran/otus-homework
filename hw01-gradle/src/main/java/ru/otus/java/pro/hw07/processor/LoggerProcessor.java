package ru.otus.java.pro.hw07.processor;

import ru.otus.java.pro.hw07.model.Message;

public class LoggerProcessor implements Processor {

    private final Processor processor;

    public LoggerProcessor(Processor processor) {
        this.processor = processor;
    }

    @Override
    public Message process(Message message) {
        System.out.println("log processing message: " + message);
        return processor.process(message);
    }
}
