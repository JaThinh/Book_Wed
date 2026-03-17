package canhan.plgthinhja.controller;

import canhan.plgthinhja.entities.Category;
import canhan.plgthinhja.services.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    // 1. Hiển thị danh sách danh mục
    @GetMapping
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        return "categories/list";
    }

    // 2. Hiển thị form thêm mới
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("category", new Category());
        model.addAttribute("pageTitle", "Thêm Danh Mục Mới");
        return "categories/form";
    }

    // 3. Xử lý thêm mới
    @PostMapping("/save")
    public String saveCategory(@ModelAttribute("category") Category category) {
        categoryService.saveCategory(category);
        return "redirect:/categories";
    }

    // 4. Hiển thị form chỉnh sửa
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Category category = categoryService.getCategoryById(id);
        if (category != null) {
            model.addAttribute("category", category);
            model.addAttribute("pageTitle", "Sửa Danh Mục");
            return "categories/form";
        }
        return "redirect:/categories";
    }

    // 5. Xử lý xóa
    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        boolean deleted = categoryService.deleteCategory(id);
        if (!deleted) {
            // Thêm thông báo lỗi vào session để hiển thị trên trang list
            redirectAttributes.addFlashAttribute("errorMessage", "Danh mục chứa sách, không thể xóa!");
        } else {
            redirectAttributes.addFlashAttribute("successMessage", "Xóa danh mục thành công!");
        }
        return "redirect:/categories";
    }
}