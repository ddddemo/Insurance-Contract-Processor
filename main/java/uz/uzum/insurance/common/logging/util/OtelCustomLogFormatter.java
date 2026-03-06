package uz.uzum.insurance.common.logging.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.opentelemetry.sdk.logs.data.LogRecordData;
import org.apache.commons.lang3.StringUtils;
import uz.uzum.logformatter.format.LogFormatter;
import uz.uzum.logformatter.model.Message;
import uz.uzum.logformatter.serialization.ObjectMapperSingleton;

import java.util.Objects;

import static java.util.concurrent.TimeUnit.NANOSECONDS;

public class OtelCustomLogFormatter implements LogFormatter {
    private static final ObjectMapper objectMapper = ObjectMapperSingleton.getInstance();

    @Override
    public String format(LogRecordData log) {
        final String severityText = Objects.requireNonNullElse(log.getSeverityText(), StringUtils.EMPTY);
        Message message = Message.builder()
                .timestamp(NANOSECONDS.toMillis(log.getTimestampEpochNanos()))
                .traceId(log.getSpanContext().getTraceId())
                .severityText(severityText)
                .body(log.getBody().asString())
                .instrumentationScope(log.getInstrumentationScopeInfo().getName())
                .resource(log.getResource())
                .attributes(OtelUtils.stacktraceAttrCutMoreThan15Line(log.getAttributes()))
                .build();
        try {
            return objectMapper.writeValueAsString(message);
        } catch (JsonProcessingException e) {
            return StringUtils.EMPTY;
        }
    }
}

