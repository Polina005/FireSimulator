
package com.fire.firesimulator.service;

import com.fire.firesimulator.model.User;
import com.fire.firesimulator.repository.UserRepo;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepo userRepo;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(UserRepo userRepo) {
        this.userRepo = userRepo;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public User register(String username, String password, String email) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Введите имя пользователя.");
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Пароль должен содержать не менее 8 символов.");
        }

        if (userRepo.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException(
                    "Пользователь с таким именем уже существует.");
        }

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setGuest(false);

        return userRepo.save(user);
    }

    public User login(String username, String password) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Неверное имя пользователя или пароль."));

        if (user.isGuest()
                || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException(
                    "Неверное имя пользователя или пароль.");
        }

        return user;
    }

    public User createGuest() {
        User guest = new User();
        guest.setUsername("guest_" +
                UUID.randomUUID().toString().substring(0, 8));
        guest.setPasswordHash(null);
        guest.setEmail(null);
        guest.setGuest(true);

        return userRepo.save(guest);
    }
}
