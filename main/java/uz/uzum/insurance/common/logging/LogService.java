package uz.uzum.insurance.common.logging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;
import uz.uzum.insurance.common.logging.util.FieldsMasker;
import uz.uzum.insurance.common.logging.util.LoggingConstant;
import uz.uzum.logformatter.extractor.ContentExtractor;
import uz.uzum.logformatter.util.LogAttributesUtils;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j(topic = LoggingConstant.LOGGING_SERVICE_INSTRUMENTATION_SCOPE)
public class LogService {

    private final ContentExtractor contentExtractor;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("MMM dd, yyyy @ HH:mm:ss.SSS", Locale.US)
                    .withZone(ZoneOffset.UTC);

    private static final Set<String> SENSITIVE_HEADERS = Set.of(
            LoggingConstant.AUTHORIZATION_SENSITIVE_HEADER,
            LoggingConstant.TOKEN_SENSITIVE_HEADER,
            LoggingConstant.POSTMAN_TOKEN_SENSITIVE_HEADER,
            LoggingConstant.AUTH_TOKEN_HEADER
    );

    public void logRequestResponse(ContentCachingRequestWrapper request,
                                   ContentCachingResponseWrapper response) {
        String token = request.getHeader(LoggingConstant.AUTH_TOKEN_HEADER);

        logRequest(request);
        logResponse(request, response);
    }

    public void logRequest(ContentCachingRequestWrapper request) {
        Map<String, Object> attributes = LogAttributesUtils.extract(request);
        attributes.putAll(extractHeadersAsString(request));

        Instant startTime = (Instant) request.getAttribute(LoggingConstant.START_TIME_ATTRIBUTE);
        attributes.put(LoggingConstant.START_TIME_ATTRIBUTE, formatTimestamp(startTime));

        JsonNode requestContent = null;
        try {
            requestContent = contentExtractor.extractContent(
                    request.getContentAsByteArray(),
                    request.getCharacterEncoding(),
                    request.getContentType()
            );
        } catch (Exception e) {
            requestContent = contentExtractor.extractContent(
                    null,
                    request.getCharacterEncoding(),
                    request.getContentType()
            );
        } finally {
            JsonNode maskedContent = FieldsMasker.maskSensitiveContent(requestContent);
            LogAttributesUtils.addAttributes(
                            log.atInfo(),
                            attributes,
                            Objects.requireNonNullElse(maskedContent, JsonNodeFactory.instance.objectNode())
                    )
                    .addKeyValue(LoggingConstant.EVENT_ATTRIBUTE, LoggingConstant.EVENT_REQUEST)
                    .log(StringUtils.EMPTY);
        }
    }

    private void logResponse(ContentCachingRequestWrapper request, ContentCachingResponseWrapper response) {
        Map<String, Object> attributes = LogAttributesUtils.extract(request);
        JsonNode responseContent = null;
        try {
            responseContent = contentExtractor.extractContent(
                    response.getContentAsByteArray(),
                    response.getCharacterEncoding(),
                    response.getContentType()
            );
        } catch (Exception e) {
            responseContent = contentExtractor.extractContent(
                    null,
                    response.getCharacterEncoding(),
                    response.getContentType()
            );
        } finally {
            JsonNode maskedContent;
            String requestUri = request.getRequestURI();

            if (requestUri != null && requestUri.endsWith("/customer/passport-details")) {
                maskedContent = FieldsMasker.maskPassportDetailsContent(responseContent);
            } else {
                maskedContent = FieldsMasker.maskSensitiveContent(responseContent);
            }

            attributes.put(LoggingConstant.RESPONSE_STATUS_ATTRIBUTE, response.getStatus());
            LogAttributesUtils.addAttributes(
                            log.atInfo(),
                            attributes,
                            Objects.requireNonNullElse(maskedContent, JsonNodeFactory.instance.objectNode()))
                    .addKeyValue(LoggingConstant.EVENT_ATTRIBUTE, LoggingConstant.EVENT_RESPONSE)
                    .addKeyValue(LoggingConstant.DEVICE_ID_ATTRIBUTE, request.getHeader(LoggingConstant.DEVICE_ID_ATTRIBUTE))
                    .log(StringUtils.EMPTY);
        }
    }

    private Map<String, Object> extractHeadersAsString(ContentCachingRequestWrapper request) {
        Enumeration<String> headerNames = request.getHeaderNames();
        Map<String, Object> attributes = new HashMap<>();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            String preparedValue = maskSensitiveDataIfRequired(headerName, request.getHeader(headerName));
            attributes.put(LoggingConstant.HTTP_HEADER_ATTRIBUTE + headerName, preparedValue);
        }
        return attributes;
    }

    private String maskSensitiveDataIfRequired(String headerName, String headerValue) {
        if (SENSITIVE_HEADERS.stream().anyMatch(h -> h.equalsIgnoreCase(headerName))) {
            return LoggingConstant.FILTERED_SENSITIVE_HEADER;
        }
        return headerValue;
    }

    private String formatTimestamp(Instant timestamp) {
        return FORMATTER.format(timestamp);
    }

}
