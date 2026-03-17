package canhan.plgthinhja.controller;

import canhan.plgthinhja.services.BookService;
import canhan.plgthinhja.viewmodels.BookGetVm; // [Quan trọng] Import ViewModel
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*") // Cho phép gọi API từ bên ngoài (Postman, Mobile App)
@RequiredArgsConstructor
public class ApiController {

    private final BookService bookService;
    // Đã xóa CategoryService và CartService vì chưa dùng tới ở đây

    // 1. Lấy danh sách sách (Có phân trang)
    @GetMapping("/books")
    public ResponseEntity<List<BookGetVm>> getAllBooks(Integer pageNo, Integer pageSize, String sortBy) {
        return ResponseEntity.ok(bookService.getAllBooks(
                pageNo == null ? 0 : pageNo,
                pageSize == null ? 20 : pageSize,
                sortBy == null ? "id" : sortBy)
                .stream()
                .map(BookGetVm::from) // Chuyển đổi từ Entity sang DTO
                .toList());
    }

    // 2. Lấy chi tiết sách theo ID
    @GetMapping("/books/id/{id}")
    public ResponseEntity<BookGetVm> getBookById(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBookById(id)
                .map(BookGetVm::from)
                .orElse(null));
    }

    // 3. Xóa sách
    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> deleteBookById(@PathVariable Long id) {
        bookService.deleteBookById(id);
        return ResponseEntity.ok().build();
    }

    // 4. Tìm kiếm sách
    @GetMapping("/books/search")
    public ResponseEntity<List<BookGetVm>> searchBooks(@RequestParam String keyword) {
        // Lưu ý: Thêm @RequestParam để rõ ràng hơn
        return ResponseEntity.ok(bookService.searchBook(keyword)
                .stream()
                .map(BookGetVm::from)
                .toList());
    }
}