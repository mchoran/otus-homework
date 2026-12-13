package ru.otus.java.pro.hw07.handler;

import ru.otus.java.pro.hw07.listener.Listener;
import ru.otus.java.pro.hw07.model.Message;
import ru.otus.java.pro.hw07.processor.Processor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ComplexProcessor implements Handler {

    private final List<Listener> listeners = new ArrayList<>();
    private final List<Processor> processors;
    private final Consumer<Exception> errorHandler;

    public ComplexProcessor(List<Processor> processors, Consumer<Exception> errorHandler) {
        this.processors = List.copyOf(processors);
        this.errorHandler = errorHandler;
    }

    @Override
    public Message handle(Message message) {
        Message current = message;
        for (Processor processor : processors) {
            try {
                current = processor.process(current);
            } catch (Exception exception) {
                errorHandler.accept(exception);
            }
        }
        notifyListeners(current);
        return current;
    }

    @Override
    public void addListener(Listener listener) {
        listeners.add(listener);
    }

    @Override
    public void removeListener(Listener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners(Message message) {
        for (Listener listener : List.copyOf(listeners)) {
            try {
                listener.onUpdated(message);
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        }
    }
}
