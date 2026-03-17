package canhan.plgthinhja.utils;

import canhan.plgthinhja.services.OAuthService;
import canhan.plgthinhja.services.UserService;
import org.springframework.lang.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

        private final OAuthService oAuthService;
        private final UserService userService;

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public DaoAuthenticationProvider authenticationProvider() {
                var auth = new DaoAuthenticationProvider();
                auth.setUserDetailsService(userService);
                auth.setPasswordEncoder(passwordEncoder());
                return auth;
        }

        @Bean
        public SecurityFilterChain securityFilterChain(@NonNull HttpSecurity http) throws Exception {
                return http
                                .csrf(AbstractHttpConfigurer::disable)
                                .authorizeHttpRequests(auth -> auth
                                                // 1. Tài nguyên tĩnh
                                                .requestMatchers("/css/**", "/js/**", "/images/**", "/sb-admin/**",
                                                                "/fonts/**")
                                                .permitAll()

                                                // 2. Trang công khai
                                                .requestMatchers("/", "/login", "/register", "/forgot-password",
                                                                "/reset-password", "/error", "/oauth/**", "/contact/**")
                                                .permitAll()

                                                // 3. Quyền Admin
                                                .requestMatchers("/admin/**", "/categories/**", "/books/add",
                                                                "/books/edit/**", "/books/delete/**")
                                                .hasAuthority("ADMIN")

                                                // 4. Quyền User & Admin
                                                .requestMatchers("/books", "/books/search", "/books/add-to-cart",
                                                                "/cart", "/cart/**")
                                                .hasAnyAuthority("ADMIN", "USER")

                                                // 5. API
                                                .requestMatchers("/api/**").hasAnyAuthority("ADMIN", "USER")

                                                .anyRequest().authenticated())
                                .logout(logout -> logout
                                                .logoutUrl("/logout")
                                                .logoutSuccessUrl("/login")
                                                .deleteCookies("JSESSIONID")
                                                .invalidateHttpSession(true)
                                                .clearAuthentication(true)
                                                .permitAll())
                                .formLogin(formLogin -> formLogin
                                                .loginPage("/login")
                                                .loginProcessingUrl("/login")
                                                .defaultSuccessUrl("/")
                                                .failureUrl("/login?error")
                                                .permitAll())
                                .oauth2Login(oauth2 -> oauth2
                                                .loginPage("/login")
                                                .failureUrl("/login?error")

                                                // [QUAN TRỌNG] Sử dụng OAuthService để xử lý User + Quyền hạn
                                                .userInfoEndpoint(userInfo -> userInfo.userService(oAuthService))

                                                // [CẬP NHẬT] Handler chỉ làm nhiệm vụ chuyển hướng (vì User đã được lưu
                                                // bên Service rồi)
                                                .successHandler((request, response, authentication) -> {
                                                        response.sendRedirect("/");
                                                }))
                                .rememberMe(rememberMe -> rememberMe
                                                .key("hutech")
                                                .rememberMeCookieName("hutech")
                                                .tokenValiditySeconds(24 * 60 * 60)
                                                .userDetailsService(userService))
                                .exceptionHandling(exception -> exception.accessDeniedPage("/403"))
                                .sessionManagement(session -> session
                                                .maximumSessions(1)
                                                .expiredUrl("/login"))
                                .httpBasic(httpBasic -> httpBasic.realmName("hutech"))
                                .build();
        }
}