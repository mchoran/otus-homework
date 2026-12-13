package ru.otus.java.pro.hw07;

import ru.otus.java.pro.hw07.handler.ComplexProcessor;
import ru.otus.java.pro.hw07.listener.HistoryListener;
import ru.otus.java.pro.hw07.model.Message;
import ru.otus.java.pro.hw07.model.ObjectForMessage;
import ru.otus.java.pro.hw07.processor.ProcessorEvenSecondException;
import ru.otus.java.pro.hw07.processor.ProcessorFieldSwapper;
import ru.otus.java.pro.hw07.processor.SystemEvenSecondChecker;

import java.util.List;

public class HomeWork {

    public static void main(String[] args) {
        ComplexProcessor processor = new ComplexProcessor(
                List.of(
                        new ProcessorFieldSwapper(),
                        new ProcessorEvenSecondException(new SystemEvenSecondChecker())
                ),
                exception -> System.out.println("processor error: " + exception.getMessage())
        );

        HistoryListener historyListener = new HistoryListener();
        processor.addListener(historyListener);

        ObjectForMessage field13 = new ObjectForMessage();
        field13.setData(List.of("el1", "el2", "el3"));

        Message message = new Message.Builder(1L)
                .field1("field1")
                .field2("field2")
                .field3("field3")
                .field10("field10")
                .field11("field11")
                .field12("field12")
                .field13(field13)
                .build();

        Message result = processor.handle(message);
        System.out.println("result: " + result);
        System.out.println("history: " + historyListener.findMessageById(1L).orElseThrow());

        processor.removeListener(historyListener);
    }
}
