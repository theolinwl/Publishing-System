package com.courswork.publishing_house.services;

import com.courswork.publishing_house.dto.RegistrationDto;
import com.courswork.publishing_house.dto.UserUpdateDto;
import com.courswork.publishing_house.models.Author;
import com.courswork.publishing_house.models.Role;
import com.courswork.publishing_house.models.User;
import com.courswork.publishing_house.repositories.AuthorRepository;
import com.courswork.publishing_house.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;

import java.util.EnumSet;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AuthorRepository authorRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, AuthorRepository authorRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.authorRepository = authorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void validateRegistration(RegistrationDto dto, BindingResult result) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "error.confirmPassword", "Пароли не совпадают");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            result.rejectValue("email", "error.email", "Пользователь с таким email уже существует");
        }
    }

    public void validateUpdate(UserUpdateDto dto, BindingResult result, User currentUser) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            if (!currentUser.getEmail().equals(dto.getEmail())) {
                result.rejectValue("email", "error.email", "Пользователь с таким email уже существует");
            }
        }
        if (dto.getNewPassword() != null && !dto.getNewPassword().isBlank()) {
            if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
                result.rejectValue("confirmPassword", "error.confirmPassword", "Пароли не совпадают");
            }
            if (dto.getNewPassword().length() < 6) {
                result.rejectValue("newPassword", "error.newPassword", "Пароль должен быть не меньше 6 символов");
            }
        }
    }

    @Transactional
    public void register(RegistrationDto dto, boolean isAdmin) {
        User user = new User();
        user.setEmail(dto.getEmail());
        user.setFullName(dto.getFullName());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        String role = dto.getRoleChoice();
        if (!isAdmin) {
            if(!"USER".equals(role) && !"AUTHOR".equals(role)) {
                throw new RuntimeException("Недопустимая роль: " + role);
            }
        }

        user.setRole(Role.valueOf(role));

        userRepository.save(user);

        if("AUTHOR".equals(role)) {
            Author author = new Author();
            author.setFullName(user.getFullName());
            author.setUserAccount(user);
            authorRepository.save(author);
        }
    }

    @Transactional
    public void updateUser(String email, UserUpdateDto dto) {
        User user = findByEmail(email);
        if (dto.getEmail() != null && !dto.getEmail().isBlank()) {
            user.setEmail(dto.getEmail());
        }

        if (dto.getFullName() != null && !dto.getFullName().isBlank()) {
            user.setFullName(dto.getFullName());
        }

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));

        if (user.getRole() == Role.AUTHOR && dto.getBio() != null) {
            Author author = authorRepository.findByUserAccount(user)
                    .orElseGet(() -> {
                        Author newAuthor = new Author();
                        newAuthor.setFullName(user.getFullName());
                        newAuthor.setUserAccount(user);
                        return newAuthor;
                    });
            author.setBio(dto.getBio());
            authorRepository.save(author);
        }

        userRepository.save(user);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email, Sort.by(Sort.Direction.DESC, "id")).orElseThrow(() -> new RuntimeException("Пользователь не найден"));
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email, Sort.by(Sort.Direction.DESC, "id")).orElseThrow(() -> new RuntimeException("Пользователь не найден"));
    }

    public List<User> findAll(String query, Sort sort) {
        if (query == null || query.isBlank()) {
            return userRepository.findAll(sort);
        }

        return userRepository.findByEmail(query, sort)
                .map(List::of)
                .orElse(List.of());
    }

    public long countUsers() {
        return userRepository.count();
    }

    @Transactional
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    @Transactional
    public void updateUserRole(Long id, String role) {
        if (!EnumSet.allOf(Role.class).contains(Role.valueOf(role))) {
            throw new RuntimeException("Недопустимая роль");
        }

        Role newRole = Role.valueOf(role);
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        user.setRole(newRole);
        userRepository.save(user);
    }
}
