package ru.otus.java.pro.hw14.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Table("client")
public class Client {

    @Id
    private Long id;

    private String name;

    @MappedCollection(idColumn = "client_id")
    private Address address;

    @MappedCollection(idColumn = "client_id")
    private Set<Phone> phones = new LinkedHashSet<>();

    public Client() {
    }

    public static Client create(String name, Address address, Collection<Phone> phones) {
        Client client = new Client();
        client.name = name;
        client.address = address;
        if (phones != null) {
            client.phones = new LinkedHashSet<>(phones);
        }
        return client;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public Set<Phone> getPhones() {
        return phones;
    }

    public void setPhones(Set<Phone> phones) {
        this.phones = phones == null ? new LinkedHashSet<>() : phones;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Client client)) {
            return false;
        }
        return Objects.equals(id, client.id)
                && Objects.equals(name, client.name)
                && Objects.equals(address, client.address)
                && Objects.equals(phones, client.phones);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, address, phones);
    }

    @Override
    public String toString() {
        return "Client{id=" + id
                + ", name='" + name + '\''
                + ", address=" + address
                + ", phones=" + phones
                + '}';
    }
}
