package com.mytickets.ticketshop.service;

import com.mytickets.ticketshop.model.User;
import com.mytickets.ticketshop.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;


import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String registerUser(String username, String email, String password) {
        if (userRepository.existsByUsername(username)) {
            return "Пользователь с таким именем уже существует!";
        }
        if (userRepository.existsByEmail(email)) {
            return "Пользователь с таким email уже существует!";
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("USER");
        userRepository.save(user);

        return "Регистрация прошла успешно!";
    }

}
