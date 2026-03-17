package canhan.plgthinhja.repository;

import canhan.plgthinhja.entities.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {
    // JpaRepository đã có sẵn hàm save(), findAll(), deleteById()...
}