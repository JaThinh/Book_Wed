package canhan.plgthinhja.controller;

import canhan.plgthinhja.models.Course;
import canhan.plgthinhja.repository.BookRepository;
import canhan.plgthinhja.repository.ContactRepository;
import canhan.plgthinhja.repository.UserRepository;
import canhan.plgthinhja.services.BookService;
import canhan.plgthinhja.services.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class HomeController {

    // 1. Khai báo các Service và Repository cần dùng
    private final BookService bookService;
    private final CategoryService categoryService;
    private final ContactRepository contactRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository; // Dùng để đếm tổng sách nhanh bằng .count()

    // 2. TRANG CHỦ (DASHBOARD)
    @GetMapping
    public String home(Model model) {
        // --- PHẦN 1: LẤY SỐ LIỆU THỐNG KÊ (REAL DATA) ---

        // Tổng số danh mục (Thay thế tạm cho Doanh thu)
        // Kiểm tra list category để tránh lỗi null
        try {
            model.addAttribute("totalCategories", categoryService.getAllCategories().size());
        } catch (Exception e) {
            model.addAttribute("totalCategories", 0);
        }

        // Tổng số sách trong kho
        model.addAttribute("totalBooks", bookRepository.count());

        // Tổng số khách hàng (User)
        model.addAttribute("totalUsers", userRepository.count());

        // Tổng số góp ý (Contact)
        model.addAttribute("totalContacts", contactRepository.count());

        // --- PHẦN 2: LẤY DANH SÁCH SÁCH MỚI ---
        if (bookService != null) {
            // Lấy 4 cuốn sách đầu tiên để hiển thị (Page 0, Size 4)
            // Lưu ý: Nếu hàm trả về List thì không cần .getContent()
            model.addAttribute("books", bookService.getAllBooks(0, 4, "id"));
        }

        return "home/index";
    }

    // 3. DANH SÁCH MÔN HỌC (Giữ nguyên code cũ)
    @GetMapping("/courses")
    public String courseList(Model model) {
        List<Course> list = new ArrayList<>();
        list.add(new Course("CMP101", "Công nghệ phần mềm", "/images/cnpm.png"));
        list.add(new Course("CMP102", "Lập trình Web Java", "/images/java-web.png"));
        list.add(new Course("CMP103", "Kiểm thử phần mềm", "/images/testing.png"));
        list.add(new Course("CMP104", "Quản trị dự án", "/images/gantt-chart.png"));
        model.addAttribute("courses", list);
        return "course-list";
    }
}