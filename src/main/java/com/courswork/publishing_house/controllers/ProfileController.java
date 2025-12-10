package com.courswork.publishing_house.controllers;

import com.courswork.publishing_house.dto.PublicationDto;
import com.courswork.publishing_house.dto.UserUpdateDto;
import com.courswork.publishing_house.models.Author;
import com.courswork.publishing_house.models.Publication;
import com.courswork.publishing_house.models.Role;
import com.courswork.publishing_house.models.User;
import com.courswork.publishing_house.services.AuthorService;
import com.courswork.publishing_house.services.PublicationService;
import com.courswork.publishing_house.services.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.AccessDeniedException;
import java.util.HashSet;
import java.util.Set;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthorService authorService;

    @Autowired
    private PublicationService publicationService;

    @GetMapping
    public String getProfile(Model model) {
        User user = userService.getCurrentUser();

        UserUpdateDto dto = new UserUpdateDto();
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());

        Author author = null;
        if (user.getRole() == Role.AUTHOR) {
            author = authorService.findByUserAccount(user);
            if (author != null) {
                dto.setBio(author.getBio());
            }
        }

        model.addAttribute("userUpdateDto", dto);
        model.addAttribute("author", author);
        model.addAttribute("user", userService.getCurrentUser());
        return "profile";
    }

    @PostMapping
    public String updateProfile(@Valid @ModelAttribute("userUpdateDto") UserUpdateDto dto,
                                BindingResult result,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        User user = userService.getCurrentUser();
        Author author = null;
        if (user.getRole() == Role.AUTHOR) {
            author = authorService.findByUserAccount(user);
        }

        userService.validateUpdate(dto, result, user);

        if (result.hasErrors()) {
            if (dto.getFullName() == null || dto.getFullName().isBlank()) {
                dto.setFullName(user.getFullName());
            }
            if (dto.getEmail() == null || dto.getEmail().isBlank()) {
                dto.setEmail(user.getEmail());
            }
            if (author != null && (dto.getBio() == null || dto.getBio().isBlank())) {
                dto.setBio(author.getBio());
            }

            model.addAttribute("userUpdateDto", dto);
            model.addAttribute("author", author);
            return "profile";
        }

        userService.updateUser(user.getEmail(), dto);

        redirectAttributes.addFlashAttribute("message", "Профиль обновлен");
        return "redirect:/profile";
    }

    @PreAuthorize("hasRole('AUTHOR')")
    @GetMapping("/mypublication/new")
    public String showCreateForm(Model model) {
        PublicationDto dto = new PublicationDto();

        Set<Long> authorIds = new HashSet<>();
        User user = userService.getCurrentUser();
        Author author = authorService.findByUserAccount(user);

        authorIds.add(author.getId());
        dto.setAuthorIds(authorIds);

        model.addAttribute("publicationDto", dto);
        model.addAttribute("mode", "create");
        model.addAttribute("isAuthor", true);
        return "publications/form";
    }

    @PreAuthorize("hasRole('AUTHOR')")
    @GetMapping("/mypublication/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model) throws AccessDeniedException {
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

        publicationService.checkAuthor(dto, userService.getCurrentUser());

        model.addAttribute("publicationDto", dto);
        model.addAttribute("mode", "edit");
        model.addAttribute("isAuthor", true);
        return "publications/form";
    }

    @PreAuthorize("hasRole('AUTHOR)")
    @PostMapping("/mypublication/{id}/delete")
    public String deletePublication(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) throws AccessDeniedException {
        User currentUser = userService.getCurrentUser();

        publicationService.deleteById(id, currentUser);

        redirectAttributes.addFlashAttribute("message", "Публикация успешно удалена");
        return "redirect:/profile";
    }
}
