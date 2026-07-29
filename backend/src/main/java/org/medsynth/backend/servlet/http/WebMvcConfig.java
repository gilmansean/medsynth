package org.medsynth.backend.servlet.http;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration class that customizes the Spring MVC configuration by registering additional interceptors.
 * <p>
 * This class implements the {@link WebMvcConfigurer} interface to provide custom behavior for handling
 * HTTP requests in a Spring application. The primary responsibility of this class is to register
 * a custom {@link RequestBodyCachingInterceptor}, which enables caching of HTTP request bodies.
 * <p>
 * By adding the {@link RequestBodyCachingInterceptor} to the interceptor registry, it ensures that
 * every incoming HTTP request is processed by the interceptor. The interceptor wraps the request to
 * allow multiple reads of the request body, facilitating use cases where the body needs to be accessed
 * multiple times during the request lifecycle.
 * <p>
 * An instance of {@link RequestBodyCachingInterceptor} is injected via the constructor, leveraging
 * Spring's dependency injection mechanism.
 * <p>
 * Implements the {@code addInterceptors} method from the {@link WebMvcConfigurer} interface
 * to register the custom interceptor.
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final RequestBodyCachingInterceptor requestBodyCachingInterceptor;

    @Autowired
    public WebMvcConfig(RequestBodyCachingInterceptor requestBodyCachingInterceptor) {
        this.requestBodyCachingInterceptor = requestBodyCachingInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(requestBodyCachingInterceptor)
                .excludePathPatterns("/v1/patients", "/v1/patients/**");
    }
}
