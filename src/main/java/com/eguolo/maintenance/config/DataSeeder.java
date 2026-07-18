package com.eguolo.maintenance.config;

import com.eguolo.maintenance.entity.RequestCategory;
import com.eguolo.maintenance.entity.Role;
import com.eguolo.maintenance.entity.User;
import com.eguolo.maintenance.repository.RequestCategoryRepository;
import com.eguolo.maintenance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RequestCategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedCategories();
        seedAdminUser();
    }

    private void seedCategories() {
        if (categoryRepository.count() > 0) return;

        List<RequestCategory> categories = List.of(
                category("Electrical",         "Faulty wiring, power outages, broken sockets"),
                category("Plumbing",           "Leaking pipes, blocked drains, water supply issues"),
                category("Furniture",          "Damaged chairs, tables, shelves, or doors"),
                category("Internet / Network", "Wi-Fi outages, network port issues, connectivity problems"),
                category("Classroom Equipment","Projectors, whiteboards, air conditioning, lighting"),
                category("Hostel",             "Hostel room maintenance and general repairs"),
                category("Cleaning",           "Sanitation and general cleaning requests"),
                category("Other",              "General maintenance not covered by other categories")
        );
        categoryRepository.saveAll(categories);
        log.info("Seeded {} request categories", categories.size());
    }

    private void seedAdminUser() {
        if (userRepository.existsByEmail("admin@university.edu")) return;

        User admin = User.builder()
                .name("System Administrator")
                .email("admin@university.edu")
                .password(passwordEncoder.encode("Admin@1234"))
                .role(Role.ADMIN)
                .department("IT Department")
                .build();
        userRepository.save(admin);
        log.info("Seeded default admin user: admin@university.edu");
    }

    private RequestCategory category(String name, String description) {
        return RequestCategory.builder().name(name).description(description).build();
    }
}
