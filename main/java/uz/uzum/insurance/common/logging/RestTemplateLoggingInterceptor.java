package uz.uzum.insurance.common.logging;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import uz.uzum.insurance.common.logging.util.FieldsMasker;
import uz.uzum.insurance.common.logging.util.LoggingConstant;
import uz.uzum.logformatter.otel.instrumentation.downstream.impl.RestTemplateInstrumenter;
import uz.uzum.logformatter.util.LogAttributesUtils;
import uz.uzum.insurance.helper.ObjectMapperUtils;
import uz.uzum.insurance.common.ThreadLocalSingleton;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static uz.uzum.logformatter.util.LogAttributesUtils.addAttributes;

@Component
@Slf4j(topic = LoggingConstant.INTERCEPTOR_INSTRUMENTATION_SCOPE)
@RequiredArgsConstructor
public class RestTemplateLoggingInterceptor implements ClientHttpRequestInterceptor {

    private final RestTemplateInstrumenter restTemplateInstrumenter;

    @NonNull
    @Override
    public ClientHttpResponse intercept(HttpRequest request,
                                        byte[] body,
                                        ClientHttpRequestExecution execution) throws IOException {
        restTemplateInstrumenter.instrument(request.getHeaders());

        logRequest(request, body);

        ClientHttpResponse response = new BufferingClientHttpResponseWrapper(execution.execute(request, body));

        logResponse(request, response);

        return response;
    }

    private void logRequest(HttpRequest request, byte[] body) {
        JsonNode content = parseRequestBody(request, body);


        Map<String, Object> attributes = LogAttributesUtils.extract(request.getURI().toString(), request.getMethod());
        addAttributes(log.atInfo(), attributes, content)
                .addKeyValue(LoggingConstant.EVENT_ATTRIBUTE, LoggingConstant.EVENT_REQUEST)
                //.addKeyValue(LoggingConstant.USER_PINFL_ATTRIBUTE, ThreadLocalSingleton.getUser().pinfl())
                .log(StringUtils.EMPTY);
    }

    private void logResponse(HttpRequest request, ClientHttpResponse response) throws IOException {
        Map<String, Object> attributes = LogAttributesUtils.extract(request.getURI().toString(), request.getMethod());

        JsonNode content = parseResponseBody(response);

        attributes.put(LoggingConstant.RESPONSE_STATUS_ATTRIBUTE, response.getStatusCode().value());
        addAttributes(log.atInfo(), attributes, content)
                .addKeyValue(LoggingConstant.EVENT_ATTRIBUTE, LoggingConstant.EVENT_RESPONSE)
                //.addKeyValue(LoggingConstant.USER_PINFL_ATTRIBUTE, ThreadLocalSingleton.getUser().pinfl())
                .log(StringUtils.EMPTY);
    }

    private static class BufferingClientHttpResponseWrapper implements ClientHttpResponse {

        private final ClientHttpResponse response;
        private final byte[] body;

        public BufferingClientHttpResponseWrapper(ClientHttpResponse response) throws IOException {
            this.response = response;
            this.body = StreamUtils.copyToByteArray(response.getBody());
        }

        @NonNull
        @Override
        public InputStream getBody() {
            return new ByteArrayInputStream(this.body);
        }

        @NonNull
        @Override
        public HttpStatusCode getStatusCode() throws IOException {
            return this.response.getStatusCode();
        }

        @NonNull
        @Override
        public String getStatusText() throws IOException {
            return this.response.getStatusText();
        }

        @Override
        public void close() {
            this.response.close();
        }

        @NonNull
        @Override
        public HttpHeaders getHeaders() {
            return this.response.getHeaders();
        }
    }

    private static JsonNode parseRequestBody(HttpRequest request, byte[] body) {
        return Optional.ofNullable(body)
                .filter(b -> b.length > 0)
                .map(b -> {
                    MediaType contentType = request.getHeaders().getContentType();
                    return getJsonNode(b, contentType);
                })
                .orElseGet(() -> ObjectMapperUtils.createJsonNode("message", "Request body is empty"));
    }

    private static JsonNode parseResponseBody(ClientHttpResponse response) throws IOException {
        try (InputStream bodyStream = response.getBody()) {
            if (bodyStream.available() == 0) {
                return ObjectMapperUtils.createJsonNode("message", "Response body is empty");
            }

            byte[] bodyBytes = StreamUtils.copyToByteArray(bodyStream);
            MediaType contentType = response.getHeaders().getContentType();
            return getJsonNode(bodyBytes, contentType);
        }
    }

    private static JsonNode getJsonNode(byte[] body, MediaType contentType) {

        if (contentType == null) {
            return ObjectMapperUtils.readTree(body);
        }

        if (contentType.isCompatibleWith(MediaType.APPLICATION_JSON)) {
            return FieldsMasker.maskSensitiveContent(
                    ObjectMapperUtils.readTree(body)
            );
        }

        if (contentType.isCompatibleWith(MediaType.TEXT_XML)
                || contentType.isCompatibleWith(MediaType.APPLICATION_XML)) {

            var charset = Objects.requireNonNullElse(
                    contentType.getCharset(),
                    StandardCharsets.UTF_8
            );

            var text = new String(body, charset);
            return ObjectMapperUtils.createJsonNode("xml_content", text);
        }

        if (contentType.isCompatibleWith(MediaType.TEXT_PLAIN)
                || contentType.isCompatibleWith(MediaType.TEXT_HTML)) {

            var charset = Objects.requireNonNullElse(
                    contentType.getCharset(),
                    StandardCharsets.UTF_8
            );

            var text = new String(body, charset);
            return ObjectMapperUtils.createJsonNode("text_content", text);
        }

        if (contentType.isCompatibleWith(MediaType.IMAGE_PNG)
                || contentType.isCompatibleWith(MediaType.IMAGE_JPEG)
                || contentType.isCompatibleWith(MediaType.MULTIPART_FORM_DATA)
                || contentType.isCompatibleWith(MediaType.APPLICATION_OCTET_STREAM)
                || contentType.isCompatibleWith(MediaType.valueOf(MediaType.APPLICATION_PDF_VALUE))) {

            var placeholderMessage = String.format(
                    "Content-Type: %s, Body length: %d (binary/unparsed content)",
                    contentType, body.length
            );

            return ObjectMapperUtils.createJsonNode("binary_content", placeholderMessage);
        }

        // fallback
        try {
            return ObjectMapperUtils.readTree(body);
        } catch (Exception ex) {

            String snippet = new String(
                    Arrays.copyOf(body, Math.min(body.length, 20)),
                    StandardCharsets.US_ASCII
            ).replaceAll("\\p{C}", "?");

            String placeholderMessage = String.format(
                    "Unhandled Content-Type: %s, size=%d, first-bytes='%s'",
                    contentType, body.length, snippet
            );

            return ObjectMapperUtils.createJsonNode("unparsed_content", placeholderMessage);
        }
    }


}
