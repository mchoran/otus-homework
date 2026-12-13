package ru.otus.java.pro.hw14.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.Objects;

@Table("phone")
public class Phone {

    @Id
    private Long id;

    private String number;

    public Phone() {
    }

    public static Phone of(String number) {
        Phone phone = new Phone();
        phone.number = number;
        return phone;
    }

    public Long getId() {
        return id;
    }

    public String getNumber() {
        return number;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Phone phone)) {
            return false;
        }
        return Objects.equals(number, phone.number);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number);
    }

    @Override
    public String toString() {
        return "Phone{id=" + id + ", number='" + number + "'}";
    }
}
