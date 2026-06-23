import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*") // Permite acesso de qualquer IP/Site
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                // A MÁGICA DO STREAMING CROSS-ORIGIN ACONTECE AQUI:
                .exposedHeaders("Authorization", "Content-Range", "Accept-Ranges", "Content-Length", "Content-Type");
    }
}