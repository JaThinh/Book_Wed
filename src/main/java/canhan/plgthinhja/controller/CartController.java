package canhan.plgthinhja.controller;

import canhan.plgthinhja.services.CartService;
import canhan.plgthinhja.entities.Cart; // [QUAN TRỌNG] Import từ entities
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public String showCart(HttpSession session, Model model) {
        model.addAttribute("cart", cartService.getCart(session));
        model.addAttribute("totalPrice", cartService.getSumPrice(session));
        model.addAttribute("totalQuantity", cartService.getSumQuantity(session));
        return "book/cart";
    }

    @GetMapping("/removeFromCart/{id}")
    public String removeFromCart(HttpSession session, @PathVariable Long id) {
        Cart cart = cartService.getCart(session);
        cart.removeItems(id); // Giờ hàm này đã nhận Long, sẽ hết lỗi
        return "redirect:/cart";
    }

    @GetMapping("/updateCart/{id}/{quantity}")
    public String updateCart(HttpSession session, @PathVariable Long id, @PathVariable int quantity) {
        Cart cart = cartService.getCart(session);
        cart.updateItems(id, quantity); // Giờ hàm này đã nhận Long, sẽ hết lỗi
        return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {
        // Kiểm tra giỏ hàng có sản phẩm không
        var cart = cartService.getCart(session);
        if (cart == null || cart.getCartItems().isEmpty()) {
            return "redirect:/cart";
        }

        // Lưu đơn hàng (và gửi email)
        var invoice = cartService.saveCart(session);

        // Truyền thông tin hóa đơn sang view
        if (invoice != null) {
            model.addAttribute("invoice", invoice);
            model.addAttribute("totalPrice", invoice.getPrice());
        }

        return "book/order-success";
    }

    @GetMapping("/clearCart")
    public String clearCart(HttpSession session) {
        cartService.removeCart(session);
        return "redirect:/cart";
    }
}