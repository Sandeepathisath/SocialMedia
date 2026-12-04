package com.group12.socialmedia.service;

import com.group12.socialmedia.dto.UserRegistrationDto;
import com.group12.socialmedia.model.User;
import com.group12.socialmedia.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean isEmailTaken(String email){
        return userRepository.existsByEmail(email);
    }

    public User RegisterNewUser(UserRegistrationDto dto){
        User user = new User();
        user.setFname(dto.getFirstName());
        user.setLname(dto.getLastName());
        user.setEmail(dto.getEmail());

        String scrambledPassword = passwordEncoder.encode(dto.getPassword());
        user.setPasswordHash(scrambledPassword);

        return userRepository.save(user);
    }

    public User authenticateUser(String email, String rawPassword) {
        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            if (passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
                return user;
            }
        }
        return null;
    }
}
