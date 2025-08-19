package org.medsynth.backend.servlet.http;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor implementation that wraps incoming HTTP requests to enable caching of the request body.
 * <p>
 * The interceptor ensures that the body of a request can be read multiple times
 * during the request's processing lifecycle. It achieves this by wrapping the original
 * {@link HttpServletRequest} in a {@link CachedBodyHttpServletRequest} if it has not already been wrapped.
 * <p>
 * This is particularly useful in scenarios where the request body needs to be accessed multiple times
 * by different components in the application, such as filters or controllers.
 * <p>
 * The wrapped request is stored as an attribute in the request scope under the name "cachedBodyRequest".
 * <p>
 * Implements the {@link HandlerInterceptor} interface,
 * specifically overriding the {@code preHandle} method to perform the request wrapping operation.
 */
@Component
public class RequestBodyCachingInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(request instanceof CachedBodyHttpServletRequest)) {
            HttpServletRequest wrappedRequest = new CachedBodyHttpServletRequest(request);
            request.setAttribute("cachedBodyRequest", wrappedRequest);
        }
        return true;
    }
}