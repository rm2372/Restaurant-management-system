package com.epam.edai.run8.team14.service.Auth;

import com.epam.edai.run8.team14.dto.Auth.SignInRequestDto;
import com.epam.edai.run8.team14.dto.Auth.SignUpRequestDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AuthValidationService {

    public List<String> validateSignUp(SignUpRequestDto request) {
        List<String> errors = new ArrayList<>();

        // Validate first name
        if (request.getFirstName() == null || isValidName(request.getFirstName())) {
            errors.add("First name must be up to 50 characters. Only Latin letters, hyphens, and apostrophes are allowed.");
        }

        // Validate last name
        if (request.getLastName() == null || isValidName(request.getLastName())) {
            errors.add("Last name must be up to 50 characters. Only Latin letters, hyphens, and apostrophes are allowed.");
        }

        // Validate email
        if (request.getEmail() == null || isValidEmail(request.getEmail())) {
            errors.add("Invalid email format. Please ensure it follows the format username@domain.com.");
        }

        // Validate password
        if (request.getPassword() == null || isValidPassword(request.getPassword())) {
            errors.add("Password must be 8-16 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character.");
        }

        return errors;
    }

    public List<String> validateSignIn(SignInRequestDto request) {
        List<String> errors = new ArrayList<>();
        // Validate email
        if (request.getEmail() == null || isValidEmail(request.getEmail())) {
            errors.add("Invalid email format. Please ensure it follows the format username@domain.com.");
        }

        // Validate password
        if (request.getPassword() == null || isValidPassword(request.getPassword())) {
            errors.add("Password must be 8-16 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character.");
        }
        return errors;
    }

    public boolean isValidName(String name) {
        return !name.matches("^[A-Za-z'\\-]{1,50}$");
    }

    public boolean isValidEmail(String email) {
        return !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public boolean isValidPassword(String password) {
        return !(password.length() >= 8 &&
                password.length() <= 16 &&
                password.chars().anyMatch(Character::isUpperCase) &&
                password.chars().anyMatch(Character::isLowerCase) &&
                password.chars().anyMatch(Character::isDigit) &&
                password.matches(".*[!@#$%^&*(),.?\":{}|<>].*"));
    }
}