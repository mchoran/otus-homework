package ru.otus.java.pro.hw17.server;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/*
Сервер стримит числа firstValue + 1, firstValue + 2, ..., lastValue раз в две секунды.

Запуск: gradlew :hw01-gradle:runHw17Server
Клиент: gradlew :hw01-gradle:runHw17Client
*/
public class NumbersServer {

    public static final int PORT = 8190;

    private static final Logger log = LoggerFactory.getLogger(NumbersServer.class);

    public static void main(String[] args) throws Exception {
        Server server = ServerBuilder.forPort(PORT)
                .addService(new NumbersServiceImpl())
                .build()
                .start();
        log.info("numbers server listening on {}", PORT);
        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdown));
        server.awaitTermination();
    }
}
