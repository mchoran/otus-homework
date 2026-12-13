package ru.otus.java.pro.hw16;

import ru.otus.java.pro.hw16.model.SensorData;

import java.util.List;

public interface SensorDataBufferedWriter {
    void writeBufferedData(List<SensorData> bufferedData);
}
