package com.courswork.publishing_house.controllers;

import com.courswork.publishing_house.dto.PublicationDto;
import com.courswork.publishing_house.models.Author;
import com.courswork.publishing_house.models.Publication;
import com.courswork.publishing_house.models.Role;
import com.courswork.publishing_house.services.AuthorService;
import com.courswork.publishing_house.services.PublicationService;
import com.courswork.publishing_house.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.AccessDeniedException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/publications")
public class PublicationController {

    @Autowired
    private PublicationService publicationService;

    @Autowired
    private AuthorService authorService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String list(@RequestParam(value = "q", required = false) String query,
                       @RequestParam(value = "sort", required = false) String sortParam,
                       Model model) {
        Sort sort = mapSortParamToSort(sortParam);
        List<Publication> publications = publicationService.findAll(query, sort);
        model.addAttribute("publications", publications);
        model.addAttribute("query", query);
        model.addAttribute("sort", sortParam);
        return "publications/list";
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("publicationDto", new PublicationDto());
        model.addAttribute("availableAuthors", authorService.findAll(null, Sort.by(Sort.Direction.DESC, "id")));
        model.addAttribute("isAuthor", false);
        model.addAttribute("mode", "create");
        return "publications/form";
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE', 'AUTHOR')")
    @PostMapping
    public String createPublication(@ModelAttribute("publicationDto") PublicationDto dto,
                                    BindingResult result,
                                    RedirectAttributes redirectAttributes,
                                    Model model) {

        boolean isAuthor = (userService.getCurrentUser().getRole() == Role.AUTHOR);

        publicationService.validatePublication(dto, result, null);

        if (result.hasErrors()) {
            if (!isAuthor) {
                model.addAttribute("availableAuthors", authorService.findAll(null, Sort.by(Sort.Direction.DESC, "id")));
            }
            model.addAttribute("isAuthor", isAuthor);
            model.addAttribute("mode", "create");
            return "publications/form";
        }

        publicationService.createFromForm(dto, userService.getCurrentUser());

        redirectAttributes.addFlashAttribute("message", "Публикация успешно создана");
        if (!isAuthor) {
            return "redirect:/publications";
        } else {
            return "redirect:/profile";
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        PublicationDto dto = new PublicationDto();
        dto.setId(id);

        Publication publication = publicationService.findById(id);
        if (publication != null) {
            dto.setTitle(publication.getTitle());
            dto.setDescription(publication.getDescription());
            dto.setIsbn(publication.getIsbn());
            dto.setPublishDate(publication.getPublishDate());

            Set<Long> authorIds = new HashSet<>();
            for (Author a : publication.getAuthors()) {
                authorIds.add(a.getId());
            }
            dto.setAuthorIds(authorIds);
        }
        boolean isAuthor = (userService.getCurrentUser().getRole() == Role.AUTHOR);
        model.addAttribute("isAuthor", isAuthor);
        model.addAttribute("publicationDto", dto);
        model.addAttribute("availableAuthors", authorService.findAll(null, Sort.by(Sort.Direction.DESC, "id")));
        model.addAttribute("mode", "edit");
        return "publications/form";
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE', 'AUTHOR')")
    @PostMapping("/{id}")
    public String updatePublication(@PathVariable("id") Long id,
                               @ModelAttribute("publicationDto") PublicationDto dto,
                               BindingResult result,
                               RedirectAttributes redirectAttributes,
                               Model model) throws AccessDeniedException {
        boolean isAuthor = (userService.getCurrentUser().getRole() == Role.AUTHOR);
        Publication publication = publicationService.findById(id);

        publicationService.validatePublication(dto, result, publication);

        if (result.hasErrors()) {
            if (publication != null) {
                if (dto.getTitle() == null || dto.getTitle().isBlank()) {
                    dto.setTitle(publication.getTitle());
                }
                if (dto.getDescription() == null || dto.getDescription().isBlank()) {
                    dto.setDescription(publication.getDescription());
                }
                if (dto.getIsbn() == null || dto.getIsbn().isBlank()) {
                    dto.setIsbn(publication.getIsbn());
                }
                if (dto.getPublishDate() == null) {
                    dto.setPublishDate(publication.getPublishDate());
                }

                Set<Long> authorIds = new HashSet<>();
                for (Author a : publication.getAuthors()) {
                    authorIds.add(a.getId());
                }
                dto.setAuthorIds(authorIds);
            }
            if (!isAuthor) {
                model.addAttribute("availableAuthors", authorService.findAll(null, Sort.by(Sort.Direction.DESC, "id")));
            }
            model.addAttribute("isAuthor", isAuthor);
            model.addAttribute("publicationDto", dto);
            model.addAttribute("mode", "edit");
            return "publications/form";
        }

        publicationService.updateFromForm(dto, userService.getCurrentUser());

        redirectAttributes.addFlashAttribute("message", "Публикация успешно обновлена");
        if (!isAuthor) {
            return "redirect:/publications";
        } else {
            return "redirect:/profile";
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping("/{id}/delete")
    public String deletePublication(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) throws AccessDeniedException {
        publicationService.deleteById(id, userService.getCurrentUser());
        redirectAttributes.addFlashAttribute("message", "Публикация успешно удалена");
        return "redirect:/publications";
    }

    private Sort mapSortParamToSort(String sortParam) {
        if (sortParam == null) {
            return Sort.by(Sort.Direction.DESC, "id");
        }
        switch (sortParam) {
            case "title_asc":
                return Sort.by(Sort.Direction.ASC, "title");
            case "title_desc":
                return Sort.by(Sort.Direction.DESC, "title");
            case "date_asc":
                return Sort.by(Sort.Direction.ASC, "publishDate");
            case "date_desc":
                return Sort.by(Sort.Direction.DESC, "publishDate");
            case "author_asc":
                return Sort.by(Sort.Direction.ASC, "authors.fullName");
            case "author_desc":
                return Sort.by(Sort.Direction.DESC, "authors.fullName");
            default:
                return Sort.by(Sort.Direction.DESC, "id");
        }
    }
}
