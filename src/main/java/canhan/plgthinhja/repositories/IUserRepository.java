package canhan.plgthinhja.repositories;

import canhan.plgthinhja.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface IUserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    // [QUAN TRỌNG] Thêm hàm này để sửa lỗi gạch đỏ findByEmail bên Service
    Optional<User> findByEmail(String email);

    // Các hàm kiểm tra tồn tại
    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByPhone(String phone);
}