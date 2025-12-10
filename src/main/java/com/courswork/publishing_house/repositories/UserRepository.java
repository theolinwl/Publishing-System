package com.courswork.publishing_house.repositories;

import com.courswork.publishing_house.models.User;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email, Sort sort);
    boolean existsByEmail(String email);
}
