package canhan.plgthinhja.controller;

import canhan.plgthinhja.entities.Contact;
import canhan.plgthinhja.services.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    // 1. Hiển thị form liên hệ (Cho User)
    @GetMapping("/contact")
    public String showContactForm(Model model) {
        model.addAttribute("contact", new Contact());
        return "contact/form"; // File HTML form bạn đã có
    }

    // 2. Xử lý User gửi góp ý
    @PostMapping("/contact/submit")
    public String submitContact(@ModelAttribute("contact") Contact contact) {
        contactService.saveContact(contact);
        return "redirect:/contact?success"; // Quay lại trang cũ và báo thành công
    }

    // 3. ADMIN: Xem danh sách góp ý
    @GetMapping("/admin/contacts")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String listContacts(Model model) {
        model.addAttribute("contacts", contactService.getAllContacts());

        // QUAN TRỌNG: Phải trỏ về file danh sách, KHÔNG trỏ về form
        return "contact/list-admin";
    }

    // 4. ADMIN: Xóa góp ý
    @GetMapping("/admin/contacts/delete/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String deleteContact(@PathVariable("id") Long id) {
        contactService.deleteContact(id);
        return "redirect:/admin/contacts";
    }
}