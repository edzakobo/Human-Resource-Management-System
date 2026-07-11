package com.hr.manager.model;

import com.hr.manager.exception.InvalidInputException;

public abstract class Person {
    private final String id;
    private final String name;
    private final String contact;

    protected Person(String id, String name, String contact) throws InvalidInputException {
        if (blank(id)) {
            throw new InvalidInputException("ID is required.");
        }
        if (blank(name)) {
            throw new InvalidInputException("Name is required.");
        }
        if (blank(contact)) {
            throw new InvalidInputException("Contact is required.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.contact = contact.trim();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getContact() {
        return contact;
    }

    public abstract String getPersonType();

    protected static boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
