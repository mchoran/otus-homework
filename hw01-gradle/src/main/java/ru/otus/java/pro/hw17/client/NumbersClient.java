package ru.otus.java.pro.hw17.client;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.otus.java.pro.hw17.generated.NumberRequest;
import ru.otus.java.pro.hw17.generated.NumbersServiceGrpc;
import ru.otus.java.pro.hw17.server.NumbersServer;

import java.util.concurrent.TimeUnit;

/*
Клиент запрашивает последовательность от 0 до 30 и раз в секунду считает:
currentValue = currentValue + последнееЧислоОтСервера + 1
Число с сервера прибавляется только один раз. Если пришло несколько, берётся последнее.

Сначала запустите сервер: gradlew :hw01-gradle:runHw17Server
Затем клиент:            gradlew :hw01-gradle:runHw17Client
*/
public class NumbersClient {

    private static final Logger log = LoggerFactory.getLogger(NumbersClient.class);
    private static final int FIRST_VALUE = 0;
    private static final int LAST_VALUE = 30;
    private static final int CLIENT_STEPS = 50;

    public static void main(String[] args) throws Exception {
        log.info("numbers Client is starting...");
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", NumbersServer.PORT)
                .usePlaintext()
                .build();
        try {
            ClientStreamObserver observer = new ClientStreamObserver();
            NumbersServiceGrpc.newStub(channel).generateNumbers(
                    NumberRequest.newBuilder()
                            .setFirstValue(FIRST_VALUE)
                            .setLastValue(LAST_VALUE)
                            .build(),
                    observer);

            int currentValue = 0;
            for (int step = 0; step <= CLIENT_STEPS; step++) {
                currentValue = nextCurrentValue(currentValue, observer.takeLastValue());
                log.info("currentValue:{}", currentValue);
                Thread.sleep(TimeUnit.SECONDS.toMillis(1));
            }
        } finally {
            channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    public static int nextCurrentValue(int currentValue, int lastServerValue) {
        return currentValue + lastServerValue + 1;
    }
}
