package com.sms.studentsystem.config;

import com.sms.studentsystem.model.User;
import com.sms.studentsystem.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataIntializer {

    @Bean
    public CommandLineRunner loadSampleData(UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepository.existsByUsername("232411020030")) {
                User user = new User();
                user.setUsername("232411020030");
                user.setPassword(passwordEncoder.encode("admin"));
                user.setActive(true);
                userRepository.save(user);
            }
        };
    }

}
