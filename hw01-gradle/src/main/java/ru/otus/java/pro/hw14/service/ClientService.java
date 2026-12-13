package ru.otus.java.pro.hw14.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.java.pro.hw14.dto.ClientDto;
import ru.otus.java.pro.hw14.model.Client;
import ru.otus.java.pro.hw14.repository.ClientRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public List<Client> findAll() {
        List<Client> clients = new ArrayList<>();
        clientRepository.findAll().forEach(clients::add);
        clients.sort(Comparator.comparing(Client::getId));
        return clients;
    }

    @Transactional(readOnly = true)
    public Client getById(Long id) {
        return clientRepository.findById(id).orElseThrow(() -> new ClientNotFoundException(id));
    }

    @Transactional
    public Client create(ClientDto dto) {
        return clientRepository.save(dto.toClient());
    }

    @Transactional
    public Client update(Long id, ClientDto dto) {
        Client client = getById(id);
        dto.applyTo(client);
        return clientRepository.save(client);
    }

    @Transactional
    public void delete(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new ClientNotFoundException(id);
        }
        clientRepository.deleteById(id);
    }
}
