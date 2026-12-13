package ru.otus.java.pro.hw14.web;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.otus.java.pro.hw14.service.ClientNotFoundException;

@ControllerAdvice(assignableTypes = ClientController.class)
public class WebExceptionHandler {

    @ExceptionHandler(ClientNotFoundException.class)
    public String notFound(ClientNotFoundException exception, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", exception.getMessage());
        return "redirect:/clients";
    }
}
