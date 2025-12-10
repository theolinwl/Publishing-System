package com.courswork.publishing_house.services;

import com.courswork.publishing_house.dto.AuthorDto;
import com.courswork.publishing_house.models.Author;
import com.courswork.publishing_house.models.Publication;
import com.courswork.publishing_house.models.User;
import com.courswork.publishing_house.repositories.AuthorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthorService {

    @Autowired
    private AuthorRepository authorRepository;

    @Transactional
    public void create(AuthorDto dto) {
        Author author = new Author();
        author.setFullName(dto.getFullName());

        if (dto.getBio() != null) {
            author.setBio(dto.getBio());
        }

        author.setUserAccount(null);
        authorRepository.save(author);
    }

    @Transactional
    public void update(AuthorDto dto) {
        Author author = authorRepository.findById(dto.getId()).orElseThrow(() -> new RuntimeException("Автор не найден"));
        if (dto.getFullName() != null && !dto.getFullName().isBlank()) {
            author.setFullName(dto.getFullName());
        }

        if (dto.getBio() != null && !dto.getBio().isBlank()) {
            author.setBio(dto.getBio());
        }

        authorRepository.save(author);
    }

    public Author findByUserAccount(User user) {
        return authorRepository.findByUserAccount(user).orElseThrow(() -> new RuntimeException("Автор не найден"));
    }

    public List<Author> findAll(String query, Sort sort) {
        if (query == null || query.isBlank()) {
            return authorRepository.findAll(sort);
        }
        return authorRepository.findByFullNameContainingIgnoreCase(query, sort);
    }

    public Author findById(Long id) {
        return authorRepository.findById(id).orElseThrow(() -> new RuntimeException("Автор не найден"));
    }

    @Transactional
    public void deleteById(Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Автор не найден"));

        for (Publication publication : author.getPublications()) {
            publication.getAuthors().remove(author);
        }

        authorRepository.delete(author);
    }

    public long countAuthors() {
        return authorRepository.count();
    }
}
