package uz.uzum.insurance.common.logging.util;

import lombok.experimental.UtilityClass;

@UtilityClass
public class LoggingConstant {

    public static final String RESPONSE_STATUS_ATTRIBUTE = "response.status";
    public static final String HTTP_HEADER_ATTRIBUTE = "http.header.";
    public static final String AUTHORIZATION_SENSITIVE_HEADER = "Authorization";
    public static final String TOKEN_SENSITIVE_HEADER = "token";
    public static final String POSTMAN_TOKEN_SENSITIVE_HEADER = "postman-token";
    public static final String FILTERED_SENSITIVE_HEADER = "[FILTERED]";
    public static final String LOGGING_SERVICE_INSTRUMENTATION_SCOPE = "uz.uzum.insurance.common.logging.LogService";
    public static final String EVENT_REQUEST = "REQUEST";
    public static final String EVENT_RESPONSE = "RESPONSE";
    public static final String EVENT_ATTRIBUTE = "event";
    public static final String USER_ID_ATTRIBUTE = "user-id";
    public static final String USER_PINFL_ATTRIBUTE = "user-pinfl";
    public static final String DEVICE_ID_ATTRIBUTE = "device-id";
    public static final String INSURANCE_SERVICE_NAME = "INSURANCE BACKEND";
    public static final String INSURANCE_TRACER_NAME = "insurance-tracer";
    public static final String INTERCEPTOR_INSTRUMENTATION_SCOPE = "uz.uzum.insurance.common.logging.RestTemplateLoggingInterceptor";
    public static final String AUTH_TOKEN_HEADER = "Auth-token";
    public static final String START_TIME_ATTRIBUTE = "start-time";
}
