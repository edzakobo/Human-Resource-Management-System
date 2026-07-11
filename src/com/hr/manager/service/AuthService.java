package com.hr.manager.service;

import com.hr.manager.exception.InvalidInputException;

public class AuthService {
    public void login(String username, String pin) throws InvalidInputException {
        if (username == null || username.trim().isEmpty()) {
            throw new InvalidInputException("Enter HR username.");
        }
        if (pin == null || pin.trim().isEmpty()) {
            throw new InvalidInputException("Enter HR PIN.");
        }
        if (!"hrmanager".equalsIgnoreCase(username.trim()) || !"4516".equals(pin.trim())) {
            throw new InvalidInputException("Invalid login. Use hrmanager / 4516.");
        }
    }
}
