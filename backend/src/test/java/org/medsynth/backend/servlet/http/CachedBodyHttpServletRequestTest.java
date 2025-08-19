package org.medsynth.backend.servlet.http;

import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CachedBodyHttpServletRequestTest {

    @Test
    void testGetInputStreamReadsCachedBody() throws IOException {
        // Arrange
        String requestBody = "test body";
        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getInputStream()).thenReturn(createServletInputStream(requestBody));

        CachedBodyHttpServletRequest cachedRequest = new CachedBodyHttpServletRequest(mockRequest);

        // Act
        ServletInputStream servletInputStream = cachedRequest.getInputStream();
        byte[] result = servletInputStream.readAllBytes();

        // Assert
        assertNotNull(result);
        assertArrayEquals(requestBody.getBytes(), result);
    }

    private ServletInputStream createServletInputStream(String body) {
        return new ServletInputStream() {
            private final ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(body.getBytes());

            @Override
            public boolean isFinished() {
                return byteArrayInputStream.available() == 0;
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setReadListener(jakarta.servlet.ReadListener readListener) {

            }

            @Override
            public int read() throws IOException {
                return byteArrayInputStream.read();
            }
        };
    }

    @Test
    void testGetInputStreamIsReadyAlwaysTrue() throws IOException {
        // Arrange
        String requestBody = "ready";
        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getInputStream()).thenReturn(createServletInputStream(requestBody));

        CachedBodyHttpServletRequest cachedRequest = new CachedBodyHttpServletRequest(mockRequest);

        // Act
        ServletInputStream servletInputStream = cachedRequest.getInputStream();

        // Assert
        assertTrue(servletInputStream.isReady());
    }

    @Test
    void testGetInputStreamReadsCorrectlyWhenEmpty() throws IOException {
        // Arrange
        String requestBody = "";
        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getInputStream()).thenReturn(createServletInputStream(requestBody));

        CachedBodyHttpServletRequest cachedRequest = new CachedBodyHttpServletRequest(mockRequest);

        // Act
        ServletInputStream servletInputStream = cachedRequest.getInputStream();
        byte[] result = servletInputStream.readAllBytes();

        // Assert
        assertNotNull(result);
        assertArrayEquals(requestBody.getBytes(), result);
    }
}