package uz.uzum.insurance.common.logging;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Tracer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import uz.uzum.insurance.common.logging.util.LoggingConstant;
import uz.uzum.insurance.common.logging.util.OtelCustomLogFormatter;
import uz.uzum.logformatter.config.OpenTelemetrySdkComponentsFactory;
import uz.uzum.logformatter.extractor.ContentExtractor;
import uz.uzum.logformatter.otel.instrumentation.downstream.impl.RestTemplateInstrumenter;

@Configuration
public class OpenTelemetryConfiguration {

    @Bean
    public OpenTelemetry openTelemetry() {
        return OpenTelemetrySdkComponentsFactory.createOpenTelemetryForLog4j2(
                OpenTelemetrySdkComponentsFactory.createLoggerProvider(
                        new OtelCustomLogFormatter(),
                        LoggingConstant.INSURANCE_SERVICE_NAME
                ),
                OpenTelemetrySdkComponentsFactory.createTracerProvider()
        );
    }

    @Bean
    public Tracer openTelemetryTracer(OpenTelemetry openTelemetry) {
        return openTelemetry.getTracer(LoggingConstant.INSURANCE_TRACER_NAME);
    }

    @Bean
    public ContentExtractor contentExtractor() {
        return new ContentExtractor();
    }

    @Bean
    public RestTemplateInstrumenter restTemplateInstrumenter(OpenTelemetry openTelemetry) {
        return new RestTemplateInstrumenter(openTelemetry);
    }
}
