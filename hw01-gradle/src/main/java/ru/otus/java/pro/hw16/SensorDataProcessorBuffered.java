package ru.otus.java.pro.hw16;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.otus.java.pro.hw16.model.SensorData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

public class SensorDataProcessorBuffered implements SensorDataProcessor {
    private static final Logger log = LoggerFactory.getLogger(SensorDataProcessorBuffered.class);

    private final int bufferSize;
    private final SensorDataBufferedWriter writer;
    private final Queue<SensorData> dataBuffer = new PriorityQueue<>(
            Comparator.comparing(SensorData::getMeasurementTime));

    public SensorDataProcessorBuffered(int bufferSize, SensorDataBufferedWriter writer) {
        this.bufferSize = bufferSize;
        this.writer = writer;
    }

    @Override
    public synchronized void process(SensorData data) {
        dataBuffer.add(data);
        if (dataBuffer.size() >= bufferSize) {
            flush();
        }
    }

    public synchronized void flush() {
        if (dataBuffer.isEmpty()) {
            return;
        }
        try {
            List<SensorData> bufferedData = new ArrayList<>(dataBuffer.size());
            while (!dataBuffer.isEmpty()) {
                bufferedData.add(dataBuffer.poll());
            }
            writer.writeBufferedData(bufferedData);
        } catch (Exception exception) {
            log.error("Ошибка в процессе записи буфера", exception);
        }
    }

    @Override
    public synchronized void onProcessingEnd() {
        flush();
    }
}
