package com.courswork.publishing_house.controllers;

import com.courswork.publishing_house.dto.AuthorDto;
import com.courswork.publishing_house.models.Author;
import com.courswork.publishing_house.services.AuthorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/authors")
public class AuthorController {

    @Autowired
    private AuthorService authorService;

    @GetMapping
    public String list(@RequestParam(value = "q", required = false) String query,
                       @RequestParam(value = "sort", required = false) String sortParam,
                       Model model) {
        Sort sort = mapSortParamToSort(sortParam);
        List<Author> authors = authorService.findAll(query, sort);
        model.addAttribute("authors", authors);
        model.addAttribute("query", query);
        model.addAttribute("sort", sortParam);
        return "authors/list";
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("authorDto", new AuthorDto());
        model.addAttribute("mode", "create");
        return "authors/form";
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping
    public String createAuthor(@ModelAttribute("authorDto") AuthorDto dto,
                               BindingResult result,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "authors/form";
        }

        authorService.create(dto);
        redirectAttributes.addFlashAttribute("message", "Автор успешно создан");
        return "redirect:/authors";
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        AuthorDto dto = new AuthorDto();
        dto.setId(id);

        Author author = authorService.findById(id);
        dto.setFullName(author.getFullName());
        dto.setBio(author.getBio());

        model.addAttribute("authorDto", dto);
        model.addAttribute("mode", "edit");
        return "authors/form";
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping("/{id}")
    public String updateAuthor(@PathVariable Long id,
                               @ModelAttribute("authorDto") AuthorDto dto,
                               BindingResult result,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        Author author = authorService.findById(id);
        if (result.hasErrors()) {
            if (dto.getFullName() == null || dto.getFullName().isBlank()) {
                    dto.setFullName(author.getFullName());
            }
            if (dto.getBio() == null || dto.getBio().isBlank()) {
                    dto.setBio(author.getBio());
            }

            model.addAttribute("authorDto", dto);
            model.addAttribute("mode", "edit");
            return "authors/form";
        }

        authorService.update(dto);

        redirectAttributes.addFlashAttribute("message", "Автор успешно обновлен");
        return "redirect:/authors";
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping("/{id}/delete")
    public String deleteAuthor(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        authorService.deleteById(id);
        redirectAttributes.addFlashAttribute("message", "Автор успешно удален");
        return "redirect:/authors";
    }

    private Sort mapSortParamToSort(String sortParam) {
        if (sortParam == null) {
            return Sort.by(Sort.Direction.DESC, "id");
        }
        switch (sortParam) {
            case "authors_asc":
                return Sort.by(Sort.Direction.ASC, "fullName");
            case "authors_desc":
                return Sort.by(Sort.Direction.DESC, "fullName");
            default:
                return Sort.by(Sort.Direction.DESC, "id");
        }
    }
}
