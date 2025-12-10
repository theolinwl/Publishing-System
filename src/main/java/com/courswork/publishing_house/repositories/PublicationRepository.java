package com.courswork.publishing_house.repositories;

import com.courswork.publishing_house.models.Publication;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PublicationRepository extends JpaRepository<Publication, Long> {
    boolean existsByIsbn(String isbn);

    @Query("SELECT DISTINCT p FROM Publication p LEFT JOIN p.authors a " +
            "WHERE (:q IS NULL OR :q = '' " +
            "   OR LOWER(p.title) LIKE LOWER(CONCAT('%', :q, '%')) " +
            "   OR LOWER(a.fullName) LIKE LOWER(CONCAT('%', :q, '%')) )")
    List<Publication> searchByTitleOrAuthor(@Param("q") String q, Sort sort);
}
