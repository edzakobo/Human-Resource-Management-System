package com.hr.manager.model;

import com.hr.manager.exception.InvalidInputException;

public class Department {
    private final String code;
    private final String name;
    private final String manager;

    public Department(String code, String name, String manager) throws InvalidInputException {
        if (isBlank(code)) {
            throw new InvalidInputException("Department code is required.");
        }
        if (isBlank(name)) {
            throw new InvalidInputException("Department name is required.");
        }
        if (isBlank(manager)) {
            throw new InvalidInputException("Department manager is required.");
        }
        this.code = code.trim();
        this.name = name.trim();
        this.manager = manager.trim();
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getManager() {
        return manager;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}
