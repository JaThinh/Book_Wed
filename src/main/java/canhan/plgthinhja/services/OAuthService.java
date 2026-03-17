package canhan.plgthinhja.services;

import canhan.plgthinhja.constants.Provider;
import canhan.plgthinhja.entities.Role;
import canhan.plgthinhja.entities.User;
import canhan.plgthinhja.repositories.IRoleRepository;
import canhan.plgthinhja.repositories.IUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OAuthService extends DefaultOAuth2UserService {

    private final IUserRepository userRepository;
    private final IRoleRepository roleRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        // 1. Lấy thông tin User từ Google
        OAuth2User oauth2User = super.loadUser(userRequest);
        String email = oauth2User.getAttribute("email");

        // Tạo danh sách quyền cho phiên làm việc (Session)
        Set<SimpleGrantedAuthority> authorities = new HashSet<>();

        // 2. Tìm User trong DB
        User user = userRepository.findByEmail(email).orElse(null);

        if (user != null) {
            // [TRƯỜNG HỢP 1: USER ĐÃ CÓ]
            // Nếu user đã tồn tại, lấy toàn bộ Role từ Database nạp vào Session.
            // Điều này đảm bảo nếu bạn set role ADMIN trong DB, khi login Google sẽ nhận
            // được quyền ADMIN.
            if (user.getRoles() != null) {
                user.getRoles().forEach(role -> authorities.add(new SimpleGrantedAuthority(role.getName())));
            }
        } else {
            // [TRƯỜNG HỢP 2: USER MỚI]
            // Tạo mới user và gán quyền USER mặc định
            user = new User();
            user.setEmail(email);
            user.setUsername(email);
            user.setPassword(new BCryptPasswordEncoder().encode("123456"));
            user.setProvider(Provider.GOOGLE);

            Role userRole = roleRepository.findByName("USER");
            if (userRole != null) {
                // Lưu vào DB
                user.getRoles().add(userRole);
                // Gán quyền vào Session ngay lập tức
                authorities.add(new SimpleGrantedAuthority(userRole.getName()));
            }
            userRepository.save(user);
        }

        // 3. Trả về User với danh sách quyền ĐÚNG (authorities đã được xử lý ở trên)
        return new DefaultOAuth2User(
                authorities,
                oauth2User.getAttributes(),
                "name" // Key dùng để hiển thị tên
        );
    }
}