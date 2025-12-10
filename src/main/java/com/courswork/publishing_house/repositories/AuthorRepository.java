package com.courswork.publishing_house.repositories;

import com.courswork.publishing_house.models.Author;
import com.courswork.publishing_house.models.User;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {
    Optional<Author> findByUserAccount(User user);
    List<Author> findByFullNameContainingIgnoreCase(String q, Sort sort);
}
