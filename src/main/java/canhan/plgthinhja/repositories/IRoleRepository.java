package canhan.plgthinhja.repositories;

import canhan.plgthinhja.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IRoleRepository extends JpaRepository<Role, Long> {
    // [1] Giữ lại hàm cũ theo ý bạn
    Role findRoleById(Long id);

    // [2] Thêm hàm này để UserService hoạt động được (tìm theo tên "USER")
    Role findByName(String name);
}
