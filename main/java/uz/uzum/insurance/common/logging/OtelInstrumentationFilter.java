package uz.uzum.insurance.common.logging;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import uz.uzum.logformatter.otel.instrumentation.upstream.impl.JakartaInstrumenter;

import java.io.IOException;

@Component
public class OtelInstrumentationFilter extends OncePerRequestFilter implements Ordered {

    private final JakartaInstrumenter instrumenter;

    public OtelInstrumentationFilter(OpenTelemetry openTelemetry) {
        this.instrumenter = new JakartaInstrumenter(openTelemetry, JakartaHttpServletRequestGetter.INSTANCE);
    }

    @Override
    public void doFilterInternal(HttpServletRequest request,
                                 HttpServletResponse response,
                                 FilterChain filterChain) throws ServletException, IOException {
        Context context = instrumenter.instrument(request);
        try (Scope ignored = context.makeCurrent()) {
            filterChain.doFilter(request, response);
        } finally {
            Span.fromContext(context).end();
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 1;
    }
}
