package ru.otus.java.pro.hw15;

public class NumberCounter {

    private final int min;
    private final int max;
    private int value;
    private boolean ascending = true;

    public NumberCounter(int min, int max) {
        if (min >= max) {
            throw new IllegalArgumentException("min must be less than max");
        }
        this.min = min;
        this.max = max;
        this.value = min;
    }

    public int current() {
        return value;
    }

    public void advance() {
        if (ascending) {
            if (value == max) {
                ascending = false;
                value--;
            } else {
                value++;
            }
            return;
        }
        if (value == min) {
            ascending = true;
            value++;
        } else {
            value--;
        }
    }
}
