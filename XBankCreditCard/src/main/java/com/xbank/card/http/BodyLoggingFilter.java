package com.xbank.card.http;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.SequenceInputStream;
import java.nio.charset.StandardCharsets;

@Slf4j
@Provider
public class BodyLoggingFilter implements ContainerRequestFilter {

    private static final int MAX_BODY_SIZE = 8192;
    @Override
    public void filter(ContainerRequestContext request) throws IOException {
        if (!request.hasEntity()
                || request.getMediaType() == null
                || !request.getMediaType().isCompatible(
                jakarta.ws.rs.core.MediaType.APPLICATION_JSON_TYPE)) {
            return;
        }

        InputStream original = request.getEntityStream();
        byte[] bytes = original.readNBytes(MAX_BODY_SIZE + 1);

        // Restore the consumed bytes for the resource method
        request.setEntityStream(new SequenceInputStream(
                new ByteArrayInputStream(bytes), original));

        String body = new String(bytes, 0,
                Math.min(bytes.length, MAX_BODY_SIZE),
                StandardCharsets.UTF_8);

        log.info("Request: {} {}\nBody: {}{}",
                request.getMethod(),
                request.getUriInfo().getPath(),
                body,
                bytes.length > MAX_BODY_SIZE ? " [truncated]" : "");
    }

}

