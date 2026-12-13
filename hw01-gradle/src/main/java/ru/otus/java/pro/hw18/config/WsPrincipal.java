package ru.otus.java.pro.hw18.config;

import java.security.Principal;

public class WsPrincipal implements Principal {

    private final String name;

    public WsPrincipal(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }
}
