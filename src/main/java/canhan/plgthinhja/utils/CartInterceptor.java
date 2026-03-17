package canhan.plgthinhja.utils;

import canhan.plgthinhja.entities.Cart;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class CartInterceptor implements HandlerInterceptor {

    private static final String CART_SESSION_KEY = "cart";
    private static final String CART_QUANTITY_KEY = "cartQuantity";

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull Object handler)
            throws Exception {
        try {
            HttpSession session = request.getSession(false);
            if (session != null) {
                // Lấy giỏ hàng từ session
                Cart cart = (Cart) session.getAttribute(CART_SESSION_KEY);

                // Tính tổng số lượng
                int cartQuantity = 0;
                if (cart != null && cart.getCartItems() != null && !cart.getCartItems().isEmpty()) {
                    cartQuantity = cart.getCartItems().stream()
                            .mapToInt(item -> {
                                if (item != null && item.getQuantity() > 0) {
                                    return item.getQuantity();
                                }
                                return 0;
                            })
                            .sum();
                }

                // Lưu vào request attribute để Thymeleaf có thể truy cập
                request.setAttribute(CART_QUANTITY_KEY, cartQuantity);
            }
        } catch (Exception e) {
            // Nếu có lỗi, bỏ qua, không interrupt request
            e.printStackTrace();
        }

        return true;
    }
}
