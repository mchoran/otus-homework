package ru.otus.java.pro.hw14.service;

public class ClientNotFoundException extends RuntimeException {

    public ClientNotFoundException(Long id) {
        super("Клиент не найден: " + id);
    }
}
