package canhan.plgthinhja.repositories;

import canhan.plgthinhja.entities.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface IBookRepository extends JpaRepository<Book, Long> {

    // Tìm kiếm theo Title hoặc Author hoặc Category Name
    @Query("SELECT b FROM Book b WHERE b.title LIKE %?1% OR b.author LIKE %?1% OR b.category.name LIKE %?1%")
    Page<Book> searchBook(String keyword, Pageable pageable);
}