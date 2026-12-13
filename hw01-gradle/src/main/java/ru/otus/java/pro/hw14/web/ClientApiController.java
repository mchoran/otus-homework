package ru.otus.java.pro.hw14.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.otus.java.pro.hw14.dto.ClientDto;
import ru.otus.java.pro.hw14.service.ClientService;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientApiController {

    private final ClientService clientService;

    public ClientApiController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public List<ClientDto> list() {
        return clientService.findAll().stream()
                .map(ClientDto::from)
                .toList();
    }

    @GetMapping("/{id}")
    public ClientDto get(@PathVariable Long id) {
        return ClientDto.from(clientService.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientDto create(@RequestBody ClientDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Некорректный JSON");
        }
        return ClientDto.from(clientService.create(dto));
    }

    @PutMapping("/{id}")
    public ClientDto update(@PathVariable Long id, @RequestBody ClientDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Некорректный JSON");
        }
        return ClientDto.from(clientService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        clientService.delete(id);
    }
}
