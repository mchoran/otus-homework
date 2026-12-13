package ru.otus.java.pro.hw16;

import ru.otus.java.pro.hw16.model.SensorData;

public interface SensorDataProcessor {
    void process(SensorData data);

    default void onProcessingEnd() {}
}
