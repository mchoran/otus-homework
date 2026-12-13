package ru.otus.java.pro.hw07;

import ru.otus.java.pro.hw07.handler.ComplexProcessor;
import ru.otus.java.pro.hw07.listener.ListenerPrinter;
import ru.otus.java.pro.hw07.model.Message;
import ru.otus.java.pro.hw07.processor.LoggerProcessor;
import ru.otus.java.pro.hw07.processor.ProcessorConcatFields;
import ru.otus.java.pro.hw07.processor.ProcessorUpperField10;

import java.util.List;

public class Demo {

    public static void main(String[] args) {
        ComplexProcessor processor = new ComplexProcessor(
                List.of(
                        new ProcessorConcatFields(),
                        new LoggerProcessor(new ProcessorUpperField10())
                ),
                exception -> System.out.println("processor error: " + exception.getMessage())
        );
        processor.addListener(new ListenerPrinter());

        Message message = new Message.Builder(1L)
                .field1("field1")
                .field2("field2")
                .field3("field3")
                .field10("field10")
                .build();

        Message result = processor.handle(message);
        System.out.println("result: " + result);
    }
}
