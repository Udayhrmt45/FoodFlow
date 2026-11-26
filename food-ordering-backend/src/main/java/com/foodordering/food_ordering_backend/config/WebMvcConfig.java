
package com.foodordering.food_ordering_backend.config;

import com.foodordering.food_ordering_backend.security.BearerTokenAuthenticationInterceptor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final BearerTokenAuthenticationInterceptor bearerTokenAuthenticationInterceptor;

    @Value("${app.cors.allowed-origins:http://localhost:5173}")
    private String allowedOrigins;

    public WebMvcConfig(
            BearerTokenAuthenticationInterceptor bearerTokenAuthenticationInterceptor) {

        this.bearerTokenAuthenticationInterceptor = bearerTokenAuthenticationInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(
                bearerTokenAuthenticationInterceptor)
                .addPathPatterns("/api/**");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {

        registry.addMapping("/**")
                .allowedOrigins(allowedOrigins.split(","))
                .allowedMethods(
                        "GET",
                        "POST",
                        "PUT",
                        "DELETE",
                        "PATCH",
                        "OPTIONS")
                .allowedHeaders(
                        "Authorization",
                        "Content-Type")
                .allowCredentials(false)
                .maxAge(3600);
    }
}
