package com.placement.config;

import com.placement.dto.AssessmentFormDto;
import com.placement.model.Role;
import com.placement.model.User;
import com.placement.repository.UserRepository;
import com.placement.service.AssessmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AssessmentService assessmentService;

    @Override
    public void run(String... args) throws Exception {
        // Seed Admin Account
        if (!userRepository.existsByEmail("admin@placement.com")) {
            User admin = User.builder()
                    .name("Placement Administrator")
                    .email("admin@placement.com")
                    .password(passwordEncoder.encode("admin123"))
                    .department("Placement Cell")
                    .role(Role.ROLE_ADMIN)
                    .createdDate(LocalDateTime.now().minusDays(30))
                    .build();
            userRepository.save(admin);
            System.out.println("[DataInitializer] Default Admin created: admin@placement.com / admin123");
        }

        // Seed Sample Student Account 1
        if (!userRepository.existsByEmail("john.doe@example.com")) {
            User john = User.builder()
                    .name("John Doe")
                    .email("john.doe@example.com")
                    .password(passwordEncoder.encode("student123"))
                    .department("Computer Science")
                    .role(Role.ROLE_STUDENT)
                    .createdDate(LocalDateTime.now().minusDays(15))
                    .build();
            john = userRepository.save(john);

            // Sample assessment for John
            AssessmentFormDto johnForm = new AssessmentFormDto(
                    "John Doe", "Computer Science", 8.6, 3, 2, 85, 78, 80, 75, true, true
            );
            assessmentService.saveAssessment(johnForm, john);
            System.out.println("[DataInitializer] Sample Student 1 created: john.doe@example.com / student123");
        }

        // Seed Sample Student Account 2
        if (!userRepository.existsByEmail("emily.smith@example.com")) {
            User emily = User.builder()
                    .name("Emily Smith")
                    .email("emily.smith@example.com")
                    .password(passwordEncoder.encode("student123"))
                    .department("Information Technology")
                    .role(Role.ROLE_STUDENT)
                    .createdDate(LocalDateTime.now().minusDays(10))
                    .build();
            emily = userRepository.save(emily);

            // Sample assessment for Emily
            AssessmentFormDto emilyForm = new AssessmentFormDto(
                    "Emily Smith", "Information Technology", 7.2, 1, 1, 60, 65, 70, 58, false, false
            );
            assessmentService.saveAssessment(emilyForm, emily);
            System.out.println("[DataInitializer] Sample Student 2 created: emily.smith@example.com / student123");
        }
    }
}
