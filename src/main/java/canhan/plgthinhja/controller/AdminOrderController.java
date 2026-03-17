package canhan.plgthinhja.controller;

import canhan.plgthinhja.repositories.IInvoiceRepository;
import canhan.plgthinhja.entities.Invoice;
import canhan.plgthinhja.constants.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {
    private final IInvoiceRepository invoiceRepository;

    @GetMapping
    public String listOrders(Model model) {
        List<Invoice> invoices = invoiceRepository.findAll();
        model.addAttribute("invoices", invoices);
        model.addAttribute("totalOrders", invoices.size());
        return "admin/order/list";
    }

    @GetMapping("/{id}")
    public String viewOrderDetail(@PathVariable Long id, Model model) {
        if (id != null) {
            Invoice invoice = invoiceRepository.findById(id).orElse(null);
            if (invoice != null) {
                model.addAttribute("invoice", invoice);
            }
        }
        return "admin/order/detail";
    }

    @GetMapping("/delete/{id}")
    public String deleteOrder(@PathVariable Long id) {
        if (id != null) {
            invoiceRepository.deleteById(id);
        }
        return "redirect:/admin/orders";
    }

    @PostMapping("/{id}/status")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        if (id != null) {
            Invoice invoice = invoiceRepository.findById(id).orElse(null);
            if (invoice != null) {
                invoice.setStatus(status);
                invoiceRepository.save(invoice);
            }
        }
        return "redirect:/admin/orders/" + id;
    }
}
