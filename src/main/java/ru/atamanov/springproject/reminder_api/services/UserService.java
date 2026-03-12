package ru.atamanov.springproject.reminder_api.services;

import lombok.Builder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.atamanov.springproject.reminder_api.database.repositories.UserRepository;
import ru.atamanov.springproject.reminder_api.dto.Role;
import ru.atamanov.springproject.reminder_api.models.CustomUserDetails;
import ru.atamanov.springproject.reminder_api.models.User;

import java.util.Collections;
import java.util.Optional;

@Service
public class UserService implements UserDetailsService {

    UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .map(user -> new CustomUserDetails(
                        user.getUsername(),
                        user.getPassword(),
                        Collections.singletonList(new SimpleGrantedAuthority(Role.USER.name())),
                        user.getId()
                )).orElseThrow(() -> new UsernameNotFoundException("Пользователь с таким именем не найден"));
    }

    public ru.atamanov.springproject.reminder_api.models.User createUser(ru.atamanov.springproject.reminder_api.models.User user) {
        return userRepository.save(user);
    }

    public User findOrCreateByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseGet(() -> {
                    User newUser = User.builder()
                            .email(email)
                            .username(email)
                            .password(email)
                            .build();
                    return userRepository.save(newUser);
                });
    }

    @Transactional
    public User editTelegramUsername(Integer userId, String telegramUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        if (telegramUsername.startsWith("@")) {
            telegramUsername = telegramUsername.substring(1);
        }

        user.setTelegramUsername(telegramUsername);
        return userRepository.save(user);
    }

    public Optional<User> findById(Integer userId) {
        return userRepository.findById(userId);
    }
}
