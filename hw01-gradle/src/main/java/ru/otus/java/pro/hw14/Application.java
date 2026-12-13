package ru.otus.java.pro.hw14;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/*
Стартовая страница: http://localhost:8080
Страница клиентов:  http://localhost:8080/clients
REST API:           http://localhost:8080/api/clients

Авторизация не используется. База — встроенная H2, схема создаётся при старте.
Запуск: gradlew :hw01-gradle:runHw14
*/
@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
