package com.speakhaven.config;

import com.speakhaven.entity.Admin;
import com.speakhaven.repository.AdminRepository;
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
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityManager entityManager;
    private final String seedAdminEmail;
    private final String seedAdminPassword;

    public DataSeeder(UserRepository userRepository,
                      AdminRepository adminRepository,
                      PasswordEncoder passwordEncoder,
                      EntityManager entityManager,
                      @org.springframework.beans.factory.annotation.Value("${app.seed.admin.email}") String seedAdminEmail,
                      @org.springframework.beans.factory.annotation.Value("${app.seed.admin.password}") String seedAdminPassword) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.entityManager = entityManager;
        this.seedAdminEmail = seedAdminEmail;
        this.seedAdminPassword = seedAdminPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Admin admin = userRepository.findByEmail(seedAdminEmail)
                .filter(user -> user instanceof Admin)
                .map(user -> (Admin) user)
                .orElseGet(() -> {
                    Admin created = new Admin();
                    created.setAdminId("ADM" + String.format("%04d", adminRepository.countByAdminIdStartsWith("ADM") + 1));
                    created.setPassword(passwordEncoder.encode(seedAdminPassword));
                    created.setEmail(seedAdminEmail);
                    created.setActive(true);
                    entityManager.persist(created);
                    log.info("Seeded admin account: id={} adminId={} email={}",
                            created.getId(), created.getAdminId(), created.getEmail());
                    return created;
                });
        log.info("Admin login — loginId={} email={} password={} (change the default in production)",
                admin.getAdminId(), admin.getEmail(), seedAdminPassword);
    }
}
