package ru.otus.java.pro.hw17.client;

import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.otus.java.pro.hw17.generated.NumberResponse;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Хранит только последнее число от сервера. Повторно оно не учитывается:
 * клиент забирает значение и обнуляет его.
 */
public class ClientStreamObserver implements StreamObserver<NumberResponse> {

    private static final Logger log = LoggerFactory.getLogger(ClientStreamObserver.class);

    private final AtomicInteger lastValue = new AtomicInteger();

    @Override
    public void onNext(NumberResponse response) {
        int value = response.getValue();
        log.info("new value:{}", value);
        lastValue.set(value);
    }

    public int takeLastValue() {
        return lastValue.getAndSet(0);
    }

    @Override
    public void onError(Throwable error) {
        log.error("request failed", error);
    }

    @Override
    public void onCompleted() {
        log.info("request completed");
    }
}
