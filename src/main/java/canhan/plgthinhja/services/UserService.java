package canhan.plgthinhja.services;

import canhan.plgthinhja.constants.Provider;
import canhan.plgthinhja.entities.PasswordResetToken;
import canhan.plgthinhja.entities.Role;
import canhan.plgthinhja.entities.User;
import canhan.plgthinhja.repositories.IPasswordResetTokenRepository;
import canhan.plgthinhja.repositories.IRoleRepository;
import canhan.plgthinhja.repositories.IUserRepository;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.List; // [QUAN TRỌNG] Thêm import này
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final IUserRepository userRepository;
    private final IRoleRepository roleRepository;
    private final IPasswordResetTokenRepository tokenRepository;

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // === CÁC HÀM XỬ LÝ QUÊN MẬT KHẨU ===
    public Optional<User> findUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    // 1. Tạo Token
    public String createPasswordResetToken(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            String token = UUID.randomUUID().toString();
            PasswordResetToken myToken = new PasswordResetToken();
            myToken.setToken(token);
            myToken.setUser(user);
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MINUTE, 24 * 60);
            myToken.setExpiryDate(cal.getTime());
            tokenRepository.save(myToken);
            return token;
        }
        return null;
    }

    // 2. Validate Token
    public String validatePasswordResetToken(String token) {
        PasswordResetToken passToken = tokenRepository.findByToken(token);
        if (passToken == null) {
            return "Token không tồn tại!";
        }
        Calendar cal = Calendar.getInstance();
        if ((passToken.getExpiryDate().getTime() - cal.getTime().getTime()) <= 0) {
            return "Token đã hết hạn!";
        }
        return null;
    }

    // 3. Đổi mật khẩu
    public void updatePassword(String token, String newPassword) {
        PasswordResetToken passToken = tokenRepository.findByToken(token);
        User user = passToken.getUser();
        user.setPassword(new BCryptPasswordEncoder().encode(newPassword));
        userRepository.save(user);
        tokenRepository.delete(passToken);
    }

    // === [MỚI] CÁC HÀM QUẢN LÝ USER CHO ADMIN ===

    // Lấy tất cả user
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Xóa user (Sử dụng Transactional để đảm bảo an toàn)
    @Transactional
    public void deleteUser(Long id) {
        if (id == null)
            return;
        User user = userRepository.findById(id).orElse(null);
        if (user != null) {
            // Nhờ CascadeType.ALL trong User.java, lệnh này sẽ tự động xóa các hóa đơn liên
            // quan
            userRepository.deleteById(id);
        }
    }

    // ==========================================

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return user;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = { Exception.class, Throwable.class })
    public void save(@NotNull User user) {
        user.setPassword(new BCryptPasswordEncoder().encode(user.getPassword()));
        user.setProvider(Provider.LOCAL);
        Role userRole = roleRepository.findByName("USER");
        if (userRole != null) {
            user.getRoles().add(userRole);
        }
        userRepository.save(user);
    }

    @Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = { Exception.class, Throwable.class })
    public void saveOauthUser(String email, @NotNull String username) {
        if (userRepository.findByUsername(username).isPresent()) {
            return;
        }
        var user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(new BCryptPasswordEncoder().encode(username));
        user.setProvider(Provider.GOOGLE);
        Role userRole = roleRepository.findByName("USER");
        if (userRole != null) {
            user.getRoles().add(userRole);
        }
        userRepository.save(user);
    }
}