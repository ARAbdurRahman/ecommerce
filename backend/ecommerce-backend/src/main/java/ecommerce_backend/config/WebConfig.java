package ecommerce_backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(
            ResourceHandlerRegistry registry) {

        String location = Paths.get(uploadDir)
            .toAbsolutePath()
            .normalize()
            .toUri()
            .toString();

        registry.addResourceHandler("/uploads/products/**")
            .addResourceLocations(location);
    }

    @Override
    public void addCorsMappings(
            CorsRegistry registry) {

        registry.addMapping("/api/**")
            .allowedOrigins("http://localhost:5173")
            .allowedMethods(
                "GET", "POST", "PUT", "DELETE", "OPTIONS"
            )
            .allowedHeaders("*");
    }
}
