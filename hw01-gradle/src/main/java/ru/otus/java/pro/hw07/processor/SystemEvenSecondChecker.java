package ru.otus.java.pro.hw07.processor;

import java.time.LocalDateTime;

public class SystemEvenSecondChecker implements EvenSecondChecker {

    @Override
    public boolean isEvenSecond() {
        return LocalDateTime.now().getSecond() % 2 == 0;
    }
}
