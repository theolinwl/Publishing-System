package com.courswork.publishing_house.config;

import com.courswork.publishing_house.models.Author;
import com.courswork.publishing_house.models.Publication;
import com.courswork.publishing_house.models.Role;
import com.courswork.publishing_house.models.User;
import com.courswork.publishing_house.repositories.AuthorRepository;
import com.courswork.publishing_house.repositories.PublicationRepository;
import com.courswork.publishing_house.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PublicationRepository publicationRepository;
    private final AuthorRepository authorRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.fullname}")
    private String adminFullName;

    @Value("${app.admin.password}")
    private String adminPassword;

    public DataInitializer(UserRepository userRepository,
                           PublicationRepository publicationRepository,
                           AuthorRepository authorRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.publicationRepository = publicationRepository;
        this.authorRepository = authorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createAdminIfNotExists();
        addDataIfEmpty();
    }

    @Transactional
    private void createAdminIfNotExists() {
        if (userRepository.existsByEmail(adminEmail)) return;

        User admin = new User();
        admin.setEmail(adminEmail);
        admin.setFullName(adminFullName);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRole(Role.ADMIN);

        userRepository.save(admin);
        System.out.println("Создан администратор: " + adminEmail);
    }

    @Transactional
    private void addDataIfEmpty() {
        if (publicationRepository.count() > 0) return;

        Publication p1 = new Publication();
        p1.setTitle("Шестерка воронов");
        p1.setDescription("Узник, обуреваемый жаждой мести. Стрелок, который любит испытывать судьбу. Беглец из высших слоев общества. Шпионка, известная под кличкой Призрак. Девушка из магического ордена гришей с необычным даром. Вор с талантом выходить сухим из воды. Шесть опасных изгоев. Одно невозможное похищение.");
        p1.setIsbn("978-5-17-108154-6");
        p1.setPublishDate(LocalDate.of(2025, 11, 1));

        Author a1 = new Author();
        a1.setFullName("Ли Бардуго");
        a1.setUserAccount(null);
        p1.addAuthor(a1);

        publicationRepository.save(p1);
        authorRepository.save(a1);

        Publication p2 = new Publication();
        p2.setTitle("Братья Карамазовы");
        p2.setDescription("Самый сложный, самый многоуровневый и неоднозначный из романов Достоевского, который критики считали то «интеллектуальным детективом», то «ранним постмодернизмом», то – «лучшим из произведений о загадочной русской душе».");
        p2.setIsbn("978-5-17-139129-4");
        p2.setPublishDate(LocalDate.of(2025, 10, 20));

        Author a2 = new Author();
        a2.setFullName("Достоевский Фёдор Михайлович");
        a2.setUserAccount(null);
        p2.addAuthor(a2);

        publicationRepository.save(p2);
        authorRepository.save(a2);

        System.out.println("Добавлены демонстрационные публикации");
    }
}
