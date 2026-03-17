package canhan.plgthinhja.services;

import canhan.plgthinhja.entities.Contact;
import canhan.plgthinhja.repositories.IContactRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContactService {

    private final IContactRepository contactRepository;

    // Lưu góp ý mới (Dành cho User)
    public void saveContact(Contact contact) {
        if (contact != null) {
            contactRepository.save(contact);
        }
    }

    // Lấy tất cả góp ý (Dành cho Admin)
    public List<Contact> getAllContacts() {
        return contactRepository.findAll();
    }

    // Xóa góp ý (Dành cho Admin dọn dẹp)
    public void deleteContact(Long id) {
        if (id != null) {
            contactRepository.deleteById(id);
        }
    }
}