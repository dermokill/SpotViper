package com.spotviper;

import com.spotviper.entities.User;
import com.spotviper.entities.enums.Role;
import com.spotviper.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class SpotViperApplication implements CommandLineRunner {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public SpotViperApplication(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public static void main(String[] args) {
        SpringApplication.run(SpotViperApplication.class, args);
        System.out.println("SpotViperApplication started successfully.");
    }

    @Override
    public void run(String... args) throws Exception {

        if (!userRepository.existsByEmail("admin@gmail.com")) {
            User user = new User(
                    "admin",
                    "admin@example.com",
                    passwordEncoder.encode("123456789"),
                    "Admin User",
                    Role.ADMIN,
                    "AVATAREXAMPLEKEY"
            );
            userRepository.save(user);
        }

    }
}
