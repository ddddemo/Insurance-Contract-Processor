package uz.uzum.insurance.common.logging;

import io.opentelemetry.context.propagation.TextMapGetter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.util.StringUtils;
import uz.uzum.logformatter.otel.textmap.TextmapUtils;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;

public enum JakartaHttpServletRequestGetter implements TextMapGetter<HttpServletRequest> {
    INSTANCE;

    private static final Logger logger = Logger.getLogger(JakartaHttpServletRequestGetter.class.getName());

    private static final List<AntPathRequestMatcher> EXCLUDED_MATCHERS = Stream.of(
                    "/actuator/**",
                    "/v3/api-docs/**"
    ).map(AntPathRequestMatcher::new).toList();

    public Iterable<String> keys(HttpServletRequest carrier) {
        return Collections.list(carrier.getHeaderNames());
    }

    public String get(HttpServletRequest carrier, String key) {
        if (Objects.isNull(carrier)) {
            logger.log(Level.WARNING, "Error reading header {0}", key);
            return null;
        }

        String uuidTraceId = carrier.getHeader(key);

        if (!StringUtils.hasText(uuidTraceId)) {
            return null;
        }

        try {
            return TextmapUtils.convertUUIDToTraceId(uuidTraceId);
        } catch (IllegalArgumentException e) {
            if (isExcluded(carrier)) {
                return null;
            }
            logger.log(Level.WARNING,
                    "Invalid UUID format ''{0}'' in trace header for path {1}. New trace will be generated.",
                    new Object[]{uuidTraceId, carrier.getRequestURI()});
            return null;
        }
    }

    private boolean isExcluded(HttpServletRequest request) {
        return EXCLUDED_MATCHERS.stream().anyMatch(matcher -> matcher.matches(request));
    }
}