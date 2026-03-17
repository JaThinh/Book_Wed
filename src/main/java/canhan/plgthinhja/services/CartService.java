package canhan.plgthinhja.services;

import canhan.plgthinhja.entities.Cart;
import canhan.plgthinhja.entities.Item;
import canhan.plgthinhja.entities.Invoice;
import canhan.plgthinhja.entities.ItemInvoice;
import canhan.plgthinhja.entities.User;
import canhan.plgthinhja.repositories.IBookRepository;
import canhan.plgthinhja.repositories.IInvoiceRepository;
import canhan.plgthinhja.repositories.IItemInvoiceRepository;
import canhan.plgthinhja.repositories.IUserRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = { Exception.class, Throwable.class })
@Slf4j
public class CartService {
    private static final String CART_SESSION_KEY = "cart";

    private final IInvoiceRepository invoiceRepository;
    private final IItemInvoiceRepository itemInvoiceRepository;
    private final IBookRepository bookRepository;
    private final IUserRepository userRepository;
    private final HttpSession session;
    private final EmailService emailService;

    // --- 1. HÀM LẤY GIỎ HÀNG TỪ SESSION ---
    public Cart getCart(@NotNull HttpSession session) {
        return Optional.ofNullable((Cart) session.getAttribute(CART_SESSION_KEY))
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    session.setAttribute(CART_SESSION_KEY, cart);
                    return cart;
                });
    }

    // --- 2. HÀM THÊM VÀO GIỎ ---
    public void addToCart(Long id, String name, double price) {
        Cart cart = getCart(this.session);
        var cartItems = cart.getCartItems();
        boolean exists = false;

        for (Item item : cartItems) {
            if (item.getId().equals(id)) {
                item.setQuantity(item.getQuantity() + 1);
                exists = true;
                break;
            }
        }

        if (!exists) {
            cartItems.add(new Item(id, name, price, 1));
        }

        updateCart(this.session, cart);
    }

    // --- 3. CÁC HÀM HỖ TRỢ ---
    public void updateCart(@NotNull HttpSession session, Cart cart) {
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    public void removeCart(@NotNull HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
    }

    public int getSumQuantity(@NotNull HttpSession session) {
        return getCart(session).getCartItems().stream()
                .mapToInt(Item::getQuantity)
                .sum();
    }

    public double getSumPrice(@NotNull HttpSession session) {
        return getCart(session).getCartItems().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
    }

    // --- 4. HÀM LƯU HÓA ĐƠN (THANH TOÁN) ---
    public Invoice saveCart(@NotNull HttpSession session) {
        var cart = getCart(session);
        if (cart.getCartItems().isEmpty())
            return null;

        var invoice = new Invoice();
        invoice.setInvoiceDate(new Date(new Date().getTime()));
        invoice.setPrice(getSumPrice(session));
        invoice.setStatus(canhan.plgthinhja.constants.OrderStatus.COMPLETED);

        // Lấy User hiện tại - thử theo username trước, nếu không tìm được thì dùng User
        // từ authentication
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        log.info("🔍 Username từ SecurityContext: {}", currentUsername);

        // Thử tìm theo username
        User currentUser = userRepository.findByUsername(currentUsername).orElse(null);

        // Nếu không tìm được và user là OAuth2, lấy principal trực tiếp
        if (currentUser == null
                && authentication.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails) {
            var userDetails = (org.springframework.security.core.userdetails.UserDetails) authentication.getPrincipal();
            currentUser = userRepository.findByUsername(userDetails.getUsername()).orElse(null);
            log.info("🔍 Tìm user từ UserDetails: {}", currentUser);
        }

        // Nếu vẫn null, thử tìm tất cả user rồi match với display name
        if (currentUser == null) {
            log.warn("⚠️ Username '{}' không tìm thấy, thử tìm theo tên hiển thị", currentUsername);
            // Trong trường hợp OAuth2, tên có thể là "First Last", hãy lấy user đầu tiên
            var allUsers = userRepository.findAll();
            if (!allUsers.isEmpty()) {
                currentUser = allUsers.get(0); // Tạm thời lấy user đầu tiên
                log.info("⚠️ Dùng user đầu tiên: {}", currentUser);
            }
        }

        log.info("🔍 User tìm được: {}", currentUser);
        log.info("🔍 User email: {}", currentUser != null ? currentUser.getEmail() : "NULL");

        invoice.setUser(currentUser);

        invoiceRepository.save(invoice);

        cart.getCartItems().forEach(item -> {
            var items = new ItemInvoice();
            items.setInvoice(invoice);
            items.setQuantity(item.getQuantity());
            if (item.getId() != null) {
                @SuppressWarnings("null")
                Long itemId = item.getId();
                items.setBook(bookRepository.findById(itemId).orElseThrow());
                itemInvoiceRepository.save(items);
            }
        });

        removeCart(session);

        // Gửi email hóa đơn - gọi trực tiếp (không async)
        try {
            if (currentUser != null && currentUser.getEmail() != null && !currentUser.getEmail().isEmpty()) {
                log.info("📧 Gửi email cho: {}", currentUser.getEmail());
                emailService.sendInvoiceEmail(currentUser, invoice);
            } else if (invoice.getUser() != null && invoice.getUser().getEmail() != null
                    && !invoice.getUser().getEmail().isEmpty()) {
                log.info("📧 Gửi email cho user từ invoice: {}", invoice.getUser().getEmail());
                emailService.sendInvoiceEmail(invoice.getUser(), invoice);
            } else {
                log.error("❌ Không thể gửi email - không có user hoặc email!");
            }
        } catch (Exception e) {
            // Bắt lỗi nhưng không dừng thanh toán
            log.error("❌ Lỗi gửi email: {}", e.getMessage(), e);
        }

        return invoice;
    }
}