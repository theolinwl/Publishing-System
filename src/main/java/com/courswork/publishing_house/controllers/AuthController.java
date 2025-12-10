package com.courswork.publishing_house.controllers;

import com.courswork.publishing_house.dto.RegistrationDto;
import com.courswork.publishing_house.models.Role;
import com.courswork.publishing_house.services.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.EnumSet;

@Controller
public class AuthController {

    public final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        RegistrationDto dto = new RegistrationDto();
        dto.setRoleChoice("USER");
        model.addAttribute("registrationDto", dto);
        model.addAttribute("availableRoles", EnumSet.of(Role.USER, Role.AUTHOR));
        model.addAttribute("isAdminCreate", false);
        return "register";
    }

    @PostMapping("/register")
        public String registerUser(@Valid @ModelAttribute("registrationDto") RegistrationDto dto,
                BindingResult result,
                RedirectAttributes redirectAttributes,
                Model model) {

        boolean isAdmin = false;
        try {
            isAdmin = (userService.getCurrentUser().getRole() == Role.ADMIN);
        } catch (RuntimeException ignored) {
        }

        userService.validateRegistration(dto, result);

            if (result.hasErrors()) {
                model.addAttribute("availableRoles", isAdmin ? EnumSet.allOf(Role.class)
                        : EnumSet.of(Role.USER, Role.AUTHOR));
                model.addAttribute("isAdminCreate", isAdmin);
                return "register";
            }

            userService.register(dto, isAdmin);

            if (isAdmin) {
                redirectAttributes.addFlashAttribute("userCreateSuccess", true);
                return "redirect:/admin/users";
            } else {
                redirectAttributes.addFlashAttribute("registrationSuccess", true);
                return "redirect:/login";
            }
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }
}
