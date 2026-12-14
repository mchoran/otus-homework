package ru.otus.java.pro.hw07.processor;

import ru.otus.java.pro.hw07.model.Message;

public class ProcessorEvenSecondException implements Processor {

    private final EvenSecondChecker evenSecondChecker;

    public ProcessorEvenSecondException(EvenSecondChecker evenSecondChecker) {
        this.evenSecondChecker = evenSecondChecker;
    }

    @Override
    public Message process(Message message) {
        if (evenSecondChecker.isEvenSecond()) {
            throw new EvenSecondException("Обработка запрещена в четную секунду");
        }
        return message;
    }
}
