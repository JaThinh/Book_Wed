package canhan.plgthinhja.viewmodels;

import canhan.plgthinhja.entities.Book;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookGetVm {
    private Long id;
    private String title;
    private String author;
    private Double price;
    private String category;

    // Hàm chuyển đổi từ Entity Book sang ViewModel (DTO)
    public static BookGetVm from(@NotNull Book book) {
        return BookGetVm.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .price(book.getPrice())
                .category(book.getCategory() != null ? book.getCategory().getName() : null)
                .build();
    }
}