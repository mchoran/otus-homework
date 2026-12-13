package ru.otus.java.pro.hw14.web;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.otus.java.pro.hw14.dto.ClientDto;
import ru.otus.java.pro.hw14.model.Client;
import ru.otus.java.pro.hw14.model.Phone;
import ru.otus.java.pro.hw14.service.ClientService;

import java.util.stream.Collectors;

@Controller
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/clients")
    public String clients(Model model) {
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("name", "");
        model.addAttribute("address", "");
        model.addAttribute("phones", "");
        return "clients";
    }

    @PostMapping("/clients")
    public String create(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String phones,
            Model model,
            HttpServletResponse response) {
        try {
            clientService.create(form(null, name, address, phones));
        } catch (IllegalArgumentException exception) {
            return renderClients(model, response, exception.getMessage(), name, address, phones);
        }
        return "redirect:/clients";
    }

    @GetMapping("/clients/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Client client = clientService.getById(id);
        model.addAttribute("clientId", client.getId());
        model.addAttribute("name", client.getName());
        model.addAttribute("address", client.getAddress().getStreet());
        model.addAttribute("phones", joinPhones(client));
        return "client-edit";
    }

    @PostMapping("/clients/{id}")
    public String update(
            @PathVariable Long id,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String phones,
            Model model,
            HttpServletResponse response) {
        try {
            clientService.update(id, form(id, name, address, phones));
        } catch (IllegalArgumentException exception) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            model.addAttribute("error", exception.getMessage());
            model.addAttribute("clientId", id);
            model.addAttribute("name", name == null ? "" : name);
            model.addAttribute("address", address == null ? "" : address);
            model.addAttribute("phones", phones == null ? "" : phones);
            return "client-edit";
        }
        return "redirect:/clients";
    }

    @PostMapping("/clients/{id}/delete")
    public String delete(@PathVariable Long id) {
        clientService.delete(id);
        return "redirect:/clients";
    }

    private String renderClients(
            Model model,
            HttpServletResponse response,
            String error,
            String name,
            String address,
            String phones) {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("error", error);
        model.addAttribute("name", name == null ? "" : name);
        model.addAttribute("address", address == null ? "" : address);
        model.addAttribute("phones", phones == null ? "" : phones);
        return "clients";
    }

    private static ClientDto form(Long id, String name, String address, String phones) {
        return new ClientDto(id, name, address, ClientDto.splitPhones(phones));
    }

    private static String joinPhones(Client client) {
        return client.getPhones().stream()
                .map(Phone::getNumber)
                .sorted()
                .collect(Collectors.joining(", "));
    }
}
