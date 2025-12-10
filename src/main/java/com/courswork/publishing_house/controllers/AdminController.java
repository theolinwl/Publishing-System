package com.courswork.publishing_house.controllers;

import com.courswork.publishing_house.dto.RegistrationDto;
import com.courswork.publishing_house.models.Role;
import com.courswork.publishing_house.models.User;
import com.courswork.publishing_house.services.AuthorService;
import com.courswork.publishing_house.services.PublicationService;
import com.courswork.publishing_house.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.EnumSet;
import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthorService authorService;

    @Autowired
    private PublicationService publicationService;

    @GetMapping("/users")
    public String list(@RequestParam(value = "q", required = false) String query,
                       @RequestParam(value = "sort", required = false) String sortParam,
                       Model model) {
        Sort sort = mapSortParamToSort(sortParam);
        List<User> users = userService.findAll(query, sort);
        model.addAttribute("users", users);
        model.addAttribute("query", query);
        model.addAttribute("currentUser", userService.getCurrentUser());
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String updateUserRole(@PathVariable("id") Long userId,
                                 @RequestParam("role") String role,
                                 RedirectAttributes redirectAttributes) {
        try {
            userService.updateUserRole(userId, role);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "admin/users";
        }
        redirectAttributes.addFlashAttribute("roleUpdateSuccess", true);
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable("id") Long userId, RedirectAttributes redirectAttributes) {
        userService.deleteById(userId);
        redirectAttributes.addFlashAttribute("message", "Пользователь удален");
        return "redirect:/admin/users";
    }

    @GetMapping("/users/new")
    public String showAdminCreateForm(Model model) {
        RegistrationDto dto = new RegistrationDto();
        dto.setRoleChoice("USER");
        model.addAttribute("registrationDto", dto);
        model.addAttribute("availableRoles", EnumSet.allOf(Role.class));
        model.addAttribute("isAdminCreate", true);
        return "register";
    }

    @GetMapping("/statistics")
    public String showStatistics(Model model) {
        long totalUsers = userService.countUsers();
        model.addAttribute("totalUsers", totalUsers);

        long totalAuthors = authorService.countAuthors();
        model.addAttribute("totalAuthors", totalAuthors);

        long totalPublications = publicationService.countPublications();
        model.addAttribute("totalPublications", totalPublications);

        double avgPublicationsPerAuthor = 0;
        if (totalAuthors > 0) {
            avgPublicationsPerAuthor = (double) totalPublications / totalAuthors;
        }
        model.addAttribute("avgPublicationsPerAuthor", avgPublicationsPerAuthor);

        return "admin/statistics";
    }


    private Sort mapSortParamToSort(String sortParam) {
        if (sortParam == null) {
            return Sort.by(Sort.Direction.DESC, "id");
        }
        switch (sortParam) {
            case "email_asc":
                return Sort.by(Sort.Direction.ASC, "email");
            case "email_desc":
                return Sort.by(Sort.Direction.DESC, "email");
            case "id_asc":
                return Sort.by(Sort.Direction.ASC, "id");
            case "id_desc":
                return Sort.by(Sort.Direction.DESC, "id");
            default:
                return Sort.by(Sort.Direction.DESC, "id");
        }
    }
}
