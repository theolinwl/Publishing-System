package com.courswork.publishing_house.services;

import com.courswork.publishing_house.dto.PublicationDto;
import com.courswork.publishing_house.models.Author;
import com.courswork.publishing_house.models.Publication;
import com.courswork.publishing_house.models.Role;
import com.courswork.publishing_house.models.User;
import com.courswork.publishing_house.repositories.AuthorRepository;
import com.courswork.publishing_house.repositories.PublicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;

import java.nio.file.AccessDeniedException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class PublicationService {

    @Autowired
    private PublicationRepository publicationRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private AuthorService authorService;

    public void validatePublication(PublicationDto dto, BindingResult result, Publication publication) {
        if (dto.getIsbn() == null || dto.getIsbn().isBlank()) {
            result.rejectValue("isbn", "error.isbn", "ISBN обязателен");
        } else {
            boolean isbnExists = publicationRepository.existsByIsbn(dto.getIsbn());

            if (isbnExists && (publication == null || !dto.getIsbn().equals(publication.getIsbn()))) {
                result.rejectValue("isbn", "error.isbn", "Публикация с таким ISBN уже существует");
            }
        }

        if (dto.getTitle() == null || dto.getTitle().isBlank()) {
            result.rejectValue("title", "error.title", "Название обязателено");
        }

        if (dto.getPublishDate() == null) {
            result.rejectValue("publishDate", "error.publishDate", "Дата публикации обязательна");
        }

        if (dto.getAuthorIds() == null || dto.getAuthorIds().isEmpty()) {
            result.rejectValue("authorIds", "error.authors", "Должен быть выбран хотя бы один автор");
        }
    }


    @Transactional
    public void createFromForm(PublicationDto dto, User currentUser) {
        boolean isAuthor = currentUser.getRole() == Role.AUTHOR;
        Set<Long> authorIds = dto.getAuthorIds() != null ? dto.getAuthorIds() : new HashSet<>();

        if (isAuthor) {
            Author author = authorService.findByUserAccount(currentUser);
            authorIds = Set.of(author.getId());
        }

        Publication publication = new Publication();
        publication.setTitle(dto.getTitle());

        if (!dto.getDescription().isBlank()) {
            publication.setDescription(dto.getDescription());
        }

        publication.setPublishDate(dto.getPublishDate());
        publication.setIsbn(dto.getIsbn());

        for (Long authorId : authorIds) {
            Author author = authorRepository.findById(authorId)
                    .orElseThrow(() -> new RuntimeException("Автор не найден: " + authorId));
            publication.addAuthor(author);
        }

        publicationRepository.save(publication);
    }

    @Transactional
    public void updateFromForm(PublicationDto dto, User currentUser) throws AccessDeniedException {
        Publication publication = publicationRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Публикация не найдена: " + dto.getId()));

        boolean isAuthor = currentUser.getRole() == Role.AUTHOR;
        if (isAuthor) {
            Author author = authorService.findByUserAccount(currentUser);
            if (!publication.getAuthors().contains(author)) {
                throw new AccessDeniedException("Нельзя редактировать чужую публикацию");
            }

            dto.setAuthorIds(Set.of(author.getId()));
        }

        publication.setTitle(dto.getTitle());
        publication.setDescription(dto.getDescription());
        publication.setIsbn(dto.getIsbn());
        publication.setPublishDate(dto.getPublishDate());

        // синхронизация authors: гораздо проще очистить и поставить заново
        // убираем двунаправленные ссылки старые
        Set<Author> oldAuthors = new HashSet<>(publication.getAuthors());
        for (Author a : oldAuthors) {
            publication.removeAuthor(a);
        }

        if (dto.getAuthorIds() != null && !dto.getAuthorIds().isEmpty()) {
            for (Long authorId : dto.getAuthorIds()) {
                Author author = authorRepository.findById(authorId)
                        .orElseThrow(() -> new RuntimeException("Автор не найден: " + authorId));
                publication.addAuthor(author);
            }
        }

        publicationRepository.save(publication);
    }

    public List<Publication> findAll(String query, Sort sort) {
        return publicationRepository.searchByTitleOrAuthor(query, sort);
    }

    @Transactional
    public void deleteById(Long id, User currentUser) throws AccessDeniedException {
        Publication publication = publicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Публикация не найдена"));

        boolean isAuthor = currentUser.getRole() == Role.AUTHOR;
        if (isAuthor) {
            Author author = authorService.findByUserAccount(currentUser);
            if (!publication.getAuthors().contains(author)) {
                throw new AccessDeniedException("Нельзя удалить чужую публикацию");
            }
        }
        for (Author author : publication.getAuthors()) {
            author.getPublications().remove(publication);
        }

        publicationRepository.delete(publication);
    }


    public Publication findById(Long id) {
        return publicationRepository.findById(id).orElseThrow(() -> new RuntimeException("Публикация не найдена"));
    }

    public long countPublications() {
        return publicationRepository.count();
    }

    public void checkAuthor(PublicationDto dto, User currentUser) throws AccessDeniedException {
        Publication publication = publicationRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Публикация не найдена: " + dto.getId()));

        boolean isAuthor = currentUser.getRole() == Role.AUTHOR;
        if (isAuthor) {
            Author author = authorService.findByUserAccount(currentUser);
            if (!publication.getAuthors().contains(author)) {
                throw new AccessDeniedException("Нельзя редактировать чужую публикацию");
            }
        }
    }
}
