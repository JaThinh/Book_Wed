package canhan.plgthinhja.controller;

import canhan.plgthinhja.entities.User;
import canhan.plgthinhja.repositories.IUserRepository;
import canhan.plgthinhja.services.EmailService;
import canhan.plgthinhja.services.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final IUserRepository userRepository;
    private final EmailService emailService;

    @GetMapping("/login")
    public String login() {
        return "user/login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new User());
        return "user/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") User user,
            BindingResult bindingResult,
            Model model) {

        // [CẬP NHẬT QUAN TRỌNG] Kiểm tra thủ công xem Phone có rỗng không
        // Vì bên Entity đã bỏ @NotBlank nên ở đây phải check tay.
        if (user.getPhone() == null || user.getPhone().trim().isEmpty()) {
            bindingResult.rejectValue("phone", "error.user", "Số điện thoại không được để trống");
        } else if (userRepository.existsByPhone(user.getPhone())) {
            // Kiểm tra trùng lặp (chỉ check khi phone không rỗng)
            bindingResult.rejectValue("phone", "error.user", "Phone number already exists");
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            bindingResult.rejectValue("email", "error.user", "Email already exists");
        }
        if (userRepository.existsByUsername(user.getUsername())) {
            bindingResult.rejectValue("username", "error.user", "Username already exists");
        }

        if (bindingResult.hasErrors()) {
            var errors = bindingResult.getAllErrors().stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage).toArray(String[]::new);
            model.addAttribute("errors", errors);
            return "user/register";
        }
        userService.save(user);
        return "redirect:/login";
    }

    // === CHỨC NĂNG QUÊN MẬT KHẨU (GỬI EMAIL) ===
    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "user/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam("email") String email, Model model, HttpServletRequest request) {
        if (!userService.findUserByEmail(email).isPresent()) {
            model.addAttribute("error", "Email này chưa được đăng ký!");
            return "user/forgot-password";
        }

        String token = userService.createPasswordResetToken(email);
        if (token == null) {
            model.addAttribute("error", "Có lỗi xảy ra, vui lòng thử lại.");
            return "user/forgot-password";
        }

        String resetUrl = "http://" + request.getServerName() + ":" + request.getServerPort() + "/reset-password?token="
                + token;
        emailService.sendEmail(email, "Reset Mật Khẩu - Hutech Bookstore",
                "Chào bạn,\n\nVui lòng nhấn vào link sau để đặt lại mật khẩu của bạn:\\n" + resetUrl);

        model.addAttribute("message", "Link đặt lại mật khẩu đã được gửi tới email của bạn!");
        return "user/forgot-password";
    }

    // === CHỨC NĂNG RESET MẬT KHẨU ===
    @GetMapping("/reset-password")
    public String showResetPasswordForm(@RequestParam("token") String token, Model model) {
        String result = userService.validatePasswordResetToken(token);
        if (result != null) {
            model.addAttribute("error", result);
            return "user/login";
        }
        model.addAttribute("token", token);
        return "user/reset-password";
    }

    @PostMapping("/reset-password")
    public String processResetPassword(@RequestParam("token") String token,
            @RequestParam("password") String password, Model model) {
        String result = userService.validatePasswordResetToken(token);
        if (result != null) {
            model.addAttribute("error", result);
            return "user/login";
        }
        userService.updatePassword(token, password);
        model.addAttribute("message", "Đặt lại mật khẩu thành công! Vui lòng đăng nhập.");
        return "user/login";
    }

    // === CHỨC NĂNG XEM LỊCH SỬ ĐƠN HÀNG ===
    @GetMapping("/user/orders")
    public String viewOrders(Model model) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user != null) {
            model.addAttribute("invoices", user.getInvoices());
            model.addAttribute("totalOrders", user.getInvoices().size());
        }

        return "user/orders";
    }
}