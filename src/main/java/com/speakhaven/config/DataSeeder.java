package com.speakhaven.config;

import com.speakhaven.entity.Admin;
import com.speakhaven.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityManager entityManager;
    private final String seedAdminEmail;
    private final String seedAdminPassword;

    public DataSeeder(UserRepository userRepository,
                      PasswordEncoder passwordEncoder,
                      EntityManager entityManager,
                      @org.springframework.beans.factory.annotation.Value("${app.seed.admin.email}") String seedAdminEmail,
                      @org.springframework.beans.factory.annotation.Value("${app.seed.admin.password}") String seedAdminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.entityManager = entityManager;
        this.seedAdminEmail = seedAdminEmail;
        this.seedAdminPassword = seedAdminPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.findByEmail(seedAdminEmail).isEmpty()) {
            Admin admin = new Admin();
            admin.setPassword(passwordEncoder.encode(seedAdminPassword));
            admin.setEmail(seedAdminEmail);
            admin.setActive(true);
            entityManager.persist(admin);
            log.info("Seeded admin account: id={} email={} (change the default password in production)",
                    admin.getId(), admin.getEmail());
        }
    }
}