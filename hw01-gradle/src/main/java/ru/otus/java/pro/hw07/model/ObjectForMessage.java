package ru.otus.java.pro.hw07.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ObjectForMessage {

    private List<String> data;

    public List<String> getData() {
        return data;
    }

    public void setData(List<String> data) {
        this.data = data;
    }

    public ObjectForMessage copy() {
        ObjectForMessage copy = new ObjectForMessage();
        if (data != null) {
            copy.setData(new ArrayList<>(data));
        }
        return copy;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ObjectForMessage that)) {
            return false;
        }
        return Objects.equals(data, that.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data);
    }

    @Override
    public String toString() {
        return "ObjectForMessage{data=" + data + "}";
    }
}
