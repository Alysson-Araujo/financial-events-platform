package com.alysson.financial.common.correlation;

import jakarta.annotation.Nonnull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta. servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework. util.StringUtils;
import org. springframework.web.filter.OncePerRequestFilter;

import java. io.IOException;

/**
 * HTTP Filter that extracts or generates Correlation ID for each request.
 * - Extracts X-Correlation-Id from incoming request header
 * - Generates a new UUID if header is not present
 * - Adds correlation ID to MDC for logging
 * - Adds correlation ID to response header
 */
//@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(CorrelationIdFilter.class);

    @Override
    protected void doFilterInternal(@Nonnull HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String correlationId = extractOrGenerate(request);
            CorrelationIdHolder.setCorrelationId(correlationId);

            // Add to response header
            response.setHeader(CorrelationConstants.CORRELATION_ID_HEADER, correlationId);

            log.debug("Processing request with correlationId: {}", correlationId);

            filterChain.doFilter(request, response);

        } finally {
            // Always clear MDC to prevent memory leaks in thread pools
            CorrelationIdHolder.clear();
        }
    }

    private String extractOrGenerate(HttpServletRequest request) {
        String correlationId = request.getHeader(CorrelationConstants. CORRELATION_ID_HEADER);

        if (StringUtils.hasText(correlationId)) {
            log.debug("Correlation ID received from header: {}", correlationId);
            return correlationId;
        }

        String generated = CorrelationIdHolder. generate();
        log.debug("Correlation ID not found in header, generated: {}", generated);
        return generated;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // Skip actuator endpoints to reduce noise
        return path.startsWith("/actuator");
    }
}