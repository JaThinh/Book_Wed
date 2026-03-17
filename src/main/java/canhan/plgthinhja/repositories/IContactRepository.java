package canhan.plgthinhja.repositories;

import canhan.plgthinhja.entities.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IContactRepository extends JpaRepository<Contact, Long> {
    // Có thể thêm hàm tìm kiếm nếu cần sau này
}