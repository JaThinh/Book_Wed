package canhan.plgthinhja.services;

import canhan.plgthinhja.entities.Category;
import canhan.plgthinhja.repositories.ICategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = { Exception.class, Throwable.class })
public class CategoryService {

    private final ICategoryRepository categoryRepository;

    // 1. Lấy tất cả danh mục
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // 2. Lấy danh mục theo ID
    // Sửa lại: Trả về Category (hoặc null) thay vì Optional để Controller dễ xử lý
    public Category getCategoryById(Long id) {
        if (id == null)
            return null;
        return categoryRepository.findById(id).orElse(null);
    }

    // 3. Lưu danh mục (Dùng chung cho cả Thêm mới và Cập nhật)
    // Controller đang gọi hàm này là saveCategory
    public void saveCategory(Category category) {
        if (category != null) {
            categoryRepository.save(category);
        }
    }

    // 4. Xóa danh mục
    // Controller đang gọi hàm này là deleteCategory
    // Trả về boolean: true nếu xóa thành công, false nếu danh mục có sách
    public boolean deleteCategory(Long id) {
        if (id == null)
            return false;
        Category category = categoryRepository.findById(id).orElse(null);
        if (category == null) {
            return false; // Danh mục không tồn tại
        }

        // Kiểm tra xem danh mục có sách hay không
        if (category.getBooks() != null && !category.getBooks().isEmpty()) {
            return false; // Danh mục có sách, không cho phép xóa
        }

        // Danh mục không có sách, thực hiện xóa
        categoryRepository.deleteById(id);
        return true; // Xóa thành công
    }
}