package com.example.categoryapp.controller;

import com.example.categoryapp.entity.Category;
import com.example.categoryapp.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "5") int size,
            Model model
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Category> categoryPage = categoryService.list(keyword, pageable);

        model.addAttribute("page", categoryPage);
        model.addAttribute("keyword", keyword);

        int totalPages = categoryPage.getTotalPages();
        if (totalPages > 0) {
            model.addAttribute("pageNumbers", IntStream.range(0, totalPages).boxed().toList());
        }
        return "category/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("category", new Category());
        model.addAttribute("formTitle", "Create Category");
        model.addAttribute("isNew", true);
        return "category/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("category") Category category,
                         BindingResult result,
                         Model model) {
        if (result.hasErrors()) {
            model.addAttribute("formTitle", "Create Category");
            model.addAttribute("isNew", true);
            return "category/form";
        }
        categoryService.save(category);
        return "redirect:/categories";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Optional<Category> optional = categoryService.findById(id);
        if (optional.isEmpty()) {
            return "redirect:/categories";
        }
        model.addAttribute("category", optional.get());
        model.addAttribute("formTitle", "Edit Category");
        model.addAttribute("isNew", false);
        return "category/form";
    }

    @PutMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("category") Category category,
                         BindingResult result,
                         Model model) {
        if (result.hasErrors()) {
            model.addAttribute("formTitle", "Edit Category");
            model.addAttribute("isNew", false);
            return "category/form";
        }
        category.setId(id);
        categoryService.save(category);
        return "redirect:/categories";
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        categoryService.deleteById(id);
        return "redirect:/categories";
    }
}
