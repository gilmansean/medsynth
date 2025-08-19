package org.medsynth.backend.servlet.http;


import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * A wrapper class for {@link HttpServletRequest} that allows the request body to be cached for multiple reads.
 *
 * <p>This class reads and stores the request body upon initialization, enabling the
 * body to be retrieved or read multiple times. It is particularly useful in cases
 * where the request body is consumed by an interceptor or filter and needs to be reused
 * later in the request lifecycle.
 *
 * <p>When using this class, the original request body is stored as a byte array
 * and can be retrieved or re-read using the provided methods.
 *
 * <p>Methods overridden from {@link HttpServletRequest} include {@code getInputStream()}
 * and {@code getReader()} to serve the cached request body instead of consuming the original input stream.
 */
public class CachedBodyHttpServletRequest extends HttpServletRequestWrapper {

    private final byte[] cachedBody;

    public CachedBodyHttpServletRequest(HttpServletRequest request) throws IOException {
        super(request);
        // Read the input stream and cache the body
        InputStream requestInputStream = request.getInputStream();
        this.cachedBody = requestInputStream.readAllBytes();
    }

    public String getCachedBody() {
        return new String(cachedBody, StandardCharsets.UTF_8);
    }

    @Override
    public ServletInputStream getInputStream() {
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(cachedBody);
        return new ServletInputStream() {
            @Override
            public boolean isFinished() {
                return byteArrayInputStream.available() == 0;
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setReadListener(ReadListener readListener) {
                // No implementation needed for this use case
            }

            @Override
            public int read() throws IOException {
                return byteArrayInputStream.read();
            }
        };
    }

    @Override
    public BufferedReader getReader() throws IOException {
        return new BufferedReader(new InputStreamReader(this.getInputStream(), StandardCharsets.UTF_8));
    }


}