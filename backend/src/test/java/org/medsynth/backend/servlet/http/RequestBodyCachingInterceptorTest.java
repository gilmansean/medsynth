package org.medsynth.backend.servlet.http;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.servlet.HandlerInterceptor;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@SpringBootTest
class RequestBodyCachingInterceptorTest {

    @Test
    void testPreHandle_DoesNotWrapRequestWhenAlreadyCachedBodyHttpServletRequest() throws Exception {
        HttpServletRequest requestMock = mock(CachedBodyHttpServletRequest.class);
        HttpServletResponse responseMock = mock(HttpServletResponse.class);
        Object handlerMock = new Object();

        RequestBodyCachingInterceptor interceptor = new RequestBodyCachingInterceptor();

        boolean result = interceptor.preHandle(requestMock, responseMock, handlerMock);

        verify(requestMock, never()).setAttribute(eq("cachedBodyRequest"), any(CachedBodyHttpServletRequest.class));
        assertTrue(result);
    }
}