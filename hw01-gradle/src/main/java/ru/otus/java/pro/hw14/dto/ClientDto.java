package ru.otus.java.pro.hw14.dto;

import ru.otus.java.pro.hw14.model.Address;
import ru.otus.java.pro.hw14.model.Client;
import ru.otus.java.pro.hw14.model.Phone;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public record ClientDto(Long id, String name, String address, List<String> phones) {

    public static ClientDto from(Client client) {
        String street = client.getAddress() == null ? "" : client.getAddress().getStreet();
        List<String> numbers = client.getPhones().stream()
                .map(Phone::getNumber)
                .sorted()
                .toList();
        return new ClientDto(client.getId(), client.getName(), street, numbers);
    }

    public Client toClient() {
        String clientName = requireText(name, "Имя и адрес обязательны");
        String street = requireText(address, "Имя и адрес обязательны");
        return Client.create(clientName, Address.of(street), phoneEntities());
    }

    public void applyTo(Client client) {
        String clientName = requireText(name, "Имя и адрес обязательны");
        String street = requireText(address, "Имя и адрес обязательны");
        client.setName(clientName);
        if (client.getAddress() == null) {
            client.setAddress(Address.of(street));
        } else {
            client.getAddress().setStreet(street);
        }
        client.setPhones(phoneEntities());
    }

    private LinkedHashSet<Phone> phoneEntities() {
        LinkedHashSet<Phone> result = new LinkedHashSet<>();
        if (phones == null) {
            return result;
        }
        for (String number : phones) {
            if (number == null || number.isBlank()) {
                continue;
            }
            result.add(Phone.of(number.trim()));
        }
        return result;
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    public static List<String> splitPhones(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<String> numbers = new ArrayList<>();
        for (String part : raw.split(",")) {
            if (!part.isBlank()) {
                numbers.add(part.trim());
            }
        }
        return numbers;
    }
}
