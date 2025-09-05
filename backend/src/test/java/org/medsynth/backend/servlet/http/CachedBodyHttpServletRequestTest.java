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
                // no-op in tests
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

    // ... existing code ...

    @Test
    void testGetCachedBody_ReturnsUtf8Content() throws IOException {
        // Arrange (include non-ASCII chars)
        String requestBody = "Héllo 🌍";
        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getInputStream()).thenReturn(createServletInputStream(requestBody));

        // Act
        CachedBodyHttpServletRequest cachedRequest = new CachedBodyHttpServletRequest(mockRequest);

        // Assert
        assertEquals(requestBody, cachedRequest.getCachedBody());
    }

    @Test
    void testGetReader_ReadsFullContent() throws IOException {
        // Arrange
        String requestBody = "line1\nline2\nline3";
        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getInputStream()).thenReturn(createServletInputStream(requestBody));
        CachedBodyHttpServletRequest cachedRequest = new CachedBodyHttpServletRequest(mockRequest);

        // Act
        StringBuilder sb = new StringBuilder();
        try (var reader = cachedRequest.getReader()) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (!first) sb.append('\n');
                sb.append(line);
                first = false;
            }
        }

        // Assert
        assertEquals(requestBody, sb.toString());
    }

    @Test
    void testMultipleReads_AreIndependent() throws IOException {
        // Arrange
        String requestBody = "repeatable";
        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getInputStream()).thenReturn(createServletInputStream(requestBody));
        CachedBodyHttpServletRequest cachedRequest = new CachedBodyHttpServletRequest(mockRequest);

        // Act
        byte[] first = cachedRequest.getInputStream().readAllBytes();
        byte[] second = cachedRequest.getInputStream().readAllBytes();

        // Assert: both reads produce identical bytes
        assertArrayEquals(requestBody.getBytes(), first);
        assertArrayEquals(requestBody.getBytes(), second);
    }

    @Test
    void testIsFinished_TransitionsAfterRead() throws IOException {
        // Arrange
        String requestBody = "abc";
        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getInputStream()).thenReturn(createServletInputStream(requestBody));
        CachedBodyHttpServletRequest cachedRequest = new CachedBodyHttpServletRequest(mockRequest);

        // Act
        ServletInputStream in = cachedRequest.getInputStream();

        // Initially, not finished (since bytes are available)
        assertFalse(in.isFinished());

        // Read all bytes
        while (in.read() != -1) {
            // consume
        }

        // Now finished
        assertTrue(in.isFinished());
    }

    @Test
    void testSetReadListener_NoOp() throws IOException {
        // Arrange
        String requestBody = "noop";
        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getInputStream()).thenReturn(createServletInputStream(requestBody));
        CachedBodyHttpServletRequest cachedRequest = new CachedBodyHttpServletRequest(mockRequest);

        var in = cachedRequest.getInputStream();

        // Act & Assert: should not throw
        assertDoesNotThrow(() -> in.setReadListener(null));
    }

    @Test
    void testConstructor_PropagatesIOException() throws IOException {
        // Arrange: mock inputStream to throw IOException
        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getInputStream()).thenThrow(new IOException("boom"));

        // Act & Assert
        assertThrows(IOException.class, () -> new CachedBodyHttpServletRequest(mockRequest));
    }

}