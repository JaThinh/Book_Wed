package canhan.plgthinhja.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final CartInterceptor cartInterceptor;

    @Override
    public void addInterceptors(@NonNull InterceptorRegistry registry) {
        if (cartInterceptor != null) {
            registry.addInterceptor(cartInterceptor)
                    .addPathPatterns("/**")
                    .excludePathPatterns("/css/**", "/js/**", "/images/**", "/sb-admin/**", "/fonts/**");
        }
    }
}
