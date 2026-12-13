package ru.otus.java.pro.hw14.repository;

import org.springframework.data.repository.CrudRepository;
import ru.otus.java.pro.hw14.model.Client;

public interface ClientRepository extends CrudRepository<Client, Long> {
}
