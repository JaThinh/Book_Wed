package canhan.plgthinhja.services;

import canhan.plgthinhja.entities.Book;
import canhan.plgthinhja.repositories.IBookRepository;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List; // Đã thêm import List
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = { Exception.class, Throwable.class })
public class BookService {

    private final IBookRepository bookRepository;

    // ==========================================================
    // 1. CÁC HÀM CHÍNH (Dành cho Web có phân trang)
    // ==========================================================

    public Page<Book> getAllBooks(Integer pageNo, Integer pageSize, String sortBy) {
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by(sortBy));
        return bookRepository.findAll(pageable);
    }

    public Page<Book> searchBook(String keyword, Integer pageNo, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by("title"));
        return bookRepository.searchBook(keyword, pageable);
    }

    // ==========================================================
    // 2. CÁC HÀM HỖ TRỢ CODE CŨ (ApiController, v.v...)
    // ==========================================================

    // Hàm này giúp ApiController không bị lỗi (Mặc định lấy trang 1, 10 cuốn)
    public List<Book> getAllBooks() {
        return getAllBooks(0, 10, "id").getContent();
    }

    // Hàm này giúp ApiController search không bị lỗi
    public List<Book> searchBook(String keyword) {
        return searchBook(keyword, 0, 10).getContent();
    }

    // ==========================================================
    // 3. CÁC HÀM CƠ BẢN (Thêm, Sửa, Xóa)
    // ==========================================================

    public Optional<Book> getBookById(Long id) {
        if (id == null)
            return Optional.empty();
        return bookRepository.findById(id);
    }

    public void addBook(Book book) {
        if (book != null) {
            bookRepository.save(book);
        }
    }

    public void updateBook(@NotNull Book book) {
        if (book == null || book.getId() == null)
            return;
        @SuppressWarnings("null")
        Long bookId = book.getId();
        Book existingBook = bookRepository.findById(bookId).orElse(null);
        if (existingBook != null) {
            existingBook.setTitle(book.getTitle());
            existingBook.setAuthor(book.getAuthor());
            existingBook.setPrice(book.getPrice());
            existingBook.setCategory(book.getCategory());
            // Giữ nguyên ảnh cũ nếu không update ảnh mới
            if (book.getImage() != null && !book.getImage().isEmpty()) {
                existingBook.setImage(book.getImage());
            }
            bookRepository.save(existingBook);
        }
    }

    public void deleteBookById(Long id) {
        if (id != null) {
            bookRepository.deleteById(id);
        }
    }
}