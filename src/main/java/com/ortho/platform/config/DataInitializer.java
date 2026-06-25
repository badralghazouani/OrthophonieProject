package com.ortho.platform.config;

import com.ortho.platform.common.enums.RoleName;
import com.ortho.platform.user.Role;
import com.ortho.platform.user.RoleRepository;
import com.ortho.platform.user.User;
import com.ortho.platform.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Seeds a bootstrap admin account on first start if none exists. Roles are seeded by Liquibase. */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public DataInitializer(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            @Value("${ADMIN_EMAIL:admin@ortho.local}") String adminEmail,
            @Value("${ADMIN_PASSWORD:ChangeMe123!}") String adminPassword) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.existsByEmailIgnoreCase(adminEmail)) {
            return;
        }
        User admin = new User();
        admin.setEmail(adminEmail.toLowerCase());
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setFirstName("Platform");
        admin.setLastName("Admin");
        admin.setEnabled(true);
        for (RoleName name : new RoleName[] {RoleName.ADMIN, RoleName.INSTRUCTOR, RoleName.MEMBER}) {
            roleRepository.findByName(name).ifPresent(admin::addRole);
        }
        userRepository.save(admin);
        log.info("Bootstrap admin created: {}", adminEmail);
    }
}
