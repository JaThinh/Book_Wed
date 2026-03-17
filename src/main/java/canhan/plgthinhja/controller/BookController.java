package canhan.plgthinhja.controller;

import canhan.plgthinhja.entities.Book;
import canhan.plgthinhja.services.BookService;
import canhan.plgthinhja.services.CartService; // [MỚI] Import CartService
import canhan.plgthinhja.services.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

        private final BookService bookService;
        private final CategoryService categoryService;
        private final CartService cartService; // [MỚI] Inject CartService để dùng giỏ hàng

        // --- CÁC HÀM XỬ LÝ ---

        // 1. Danh sách sách (CÓ PHÂN TRANG)
        @GetMapping
        public String showAllBooks(
                        @RequestParam(defaultValue = "0") Integer pageNo,
                        @RequestParam(defaultValue = "10") Integer pageSize,
                        @RequestParam(defaultValue = "id") String sortBy,
                        Model model) {
                Page<Book> bookPage = bookService.getAllBooks(pageNo, pageSize, sortBy);
                model.addAttribute("books", bookPage.getContent());
                model.addAttribute("currentPage", pageNo);
                model.addAttribute("totalPages", bookPage.getTotalPages());
                model.addAttribute("categories", categoryService.getAllCategories());
                return "book/list";
        }

        // 2. Tìm kiếm sách (CÓ PHÂN TRANG)
        @GetMapping("/search")
        public String searchBook(
                        @RequestParam("keyword") String keyword,
                        @RequestParam(defaultValue = "0") Integer pageNo,
                        @RequestParam(defaultValue = "10") Integer pageSize,
                        Model model) {
                Page<Book> bookPage = bookService.searchBook(keyword, pageNo, pageSize);
                model.addAttribute("books", bookPage.getContent());
                model.addAttribute("currentPage", pageNo);
                model.addAttribute("totalPages", bookPage.getTotalPages());
                model.addAttribute("keyword", keyword);
                model.addAttribute("categories", categoryService.getAllCategories());
                return "book/list";
        }

        // --- [MỚI QUAN TRỌNG] XỬ LÝ THÊM VÀO GIỎ HÀNG ---
        @PostMapping("/add-to-cart")
        public String addToCart(@RequestParam Long id,
                        @RequestParam String name,
                        @RequestParam double price) {
                // Gọi service để thêm sách vào session giỏ hàng
                cartService.addToCart(id, name, price);

                // Sau khi thêm xong, quay lại trang danh sách sách
                return "redirect:/books";
        }
        // ------------------------------------------------

        // 3. Form thêm sách
        @GetMapping("/add")
        public String addBookForm(Model model) {
                model.addAttribute("book", new Book());
                model.addAttribute("categories", categoryService.getAllCategories());
                return "book/add";
        }

        // 4. Xử lý THÊM SÁCH (Có upload ảnh)
        @PostMapping("/add")
        public String addBook(@Valid @ModelAttribute("book") Book book,
                        BindingResult result,
                        @RequestParam("imageFile") MultipartFile imageFile,
                        Model model) {
                if (result.hasErrors()) {
                        model.addAttribute("categories", categoryService.getAllCategories());
                        return "book/add";
                }
                if (!imageFile.isEmpty()) {
                        try {
                                String fileName = saveImage(imageFile);
                                book.setImage(fileName);
                        } catch (IOException e) {
                                e.printStackTrace();
                        }
                }
                bookService.addBook(book);
                return "redirect:/books";
        }

        // 5. Form sửa sách
        @GetMapping("/edit/{id}")
        public String editBookForm(@PathVariable("id") Long id, Model model) {
                var book = bookService.getBookById(id);
                if (book.isPresent()) {
                        model.addAttribute("book", book.get());
                        model.addAttribute("categories", categoryService.getAllCategories());
                        return "book/edit";
                }
                return "redirect:/books";
        }

        // 6. Xử lý SỬA SÁCH (Có upload ảnh)
        @PostMapping("/edit")
        public String editBook(@Valid @ModelAttribute("book") Book book,
                        BindingResult result,
                        @RequestParam("imageFile") MultipartFile imageFile,
                        Model model) {
                if (result.hasErrors()) {
                        model.addAttribute("categories", categoryService.getAllCategories());
                        return "book/edit";
                }
                if (!imageFile.isEmpty()) {
                        try {
                                String fileName = saveImage(imageFile);
                                book.setImage(fileName);
                        } catch (IOException e) {
                                e.printStackTrace();
                        }
                } else {
                        var oldBook = bookService.getBookById(book.getId());
                        if (oldBook.isPresent()) {
                                book.setImage(oldBook.get().getImage());
                        }
                }
                bookService.updateBook(book);
                return "redirect:/books";
        }

        // 7. Xóa sách
        @GetMapping("/delete/{id}")
        public String deleteBook(@PathVariable("id") Long id) {
                bookService.deleteBookById(id);
                return "redirect:/books";
        }

        // --- HÀM LƯU ẢNH ---
        private String saveImage(MultipartFile file) throws IOException {
                String uploadDir = "src/main/resources/static/images/";
                String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
                Path uploadPath = Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) {
                        Files.createDirectories(uploadPath);
                }
                try (var inputStream = file.getInputStream()) {
                        Path filePath = uploadPath.resolve(fileName);
                        Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
                }
                return fileName;
        }
}