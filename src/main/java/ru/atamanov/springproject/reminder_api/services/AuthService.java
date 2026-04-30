package ru.atamanov.springproject.reminder_api.services;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import ru.atamanov.springproject.reminder_api.models.User;

@Service
public class AuthService {

    private final UserService userService;

    @Autowired
    public AuthService(UserService userService) {
        this.userService = userService;
    }

    public User getCurrentUser(Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        if (email == null || email.isEmpty()) {
            throw new RuntimeException("Email not found in JWT token");
        }

        User user = userService.findOrCreateByEmail(email);

        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            user.setEmail(email);
            userService.createUser(user);
        }

        return user;
    }

    public Integer getCurrentUserId(Jwt jwt) {
        return getCurrentUser(jwt).getId();
    }
}