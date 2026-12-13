package ru.otus.java.pro.hw18.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("message")
public record MessageEntity(@Id Long id, String roomId, String msgText) {
}
