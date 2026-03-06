package uz.uzum.insurance.common;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import uz.uzum.insurance.common.logging.LogType;
import uz.uzum.insurance.exception.BadRequestException;
import uz.uzum.insurance.exception.ServiceUnavailableException;
import uz.uzum.insurance.helper.SentryUtils;
@Slf4j
@Component
public class RestTemplateWrapper {

    private final RestTemplate restTemplate5;
    private final RestTemplate restTemplate15;
    private final RestTemplate restTemplate10;
    private final RestTemplate restTemplate60;
    private final CircuitBreakerRegistry circuitBreakerRegistry;


    public RestTemplateWrapper(
            @Qualifier("restTemplate5") RestTemplate restTemplate5,
            @Qualifier("restTemplate10") RestTemplate restTemplate10,
            @Qualifier("restTemplate15") RestTemplate restTemplate15,
            @Qualifier("restTemplate60") RestTemplate restTemplate60,
            CircuitBreakerRegistry circuitBreakerRegistry
    ) {
        this.restTemplate5 = restTemplate5;
        this.restTemplate15 = restTemplate15;
        this.restTemplate10 = restTemplate10;
        this.restTemplate60 = restTemplate60;
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    public <T> T doRequestWithDefaultResponse(
            String serviceName,
            RestTemplateType restTemplateType,
            String url,
            HttpMethod httpMethod,
            Object request,
            HttpHeaders httpHeaders,
            ParameterizedTypeReference<T> responseType,
            T defaultResponse
    ) {
        String circuitBreakerName = "CB-" + serviceName;
        try {
            if (isCircuitBreakerEnabled()) {
                CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(circuitBreakerName);
                return circuitBreaker.executeSupplier(() -> executeRequest(restTemplateType, url, httpMethod, request, httpHeaders, responseType));
            } else {
                return executeRequest(restTemplateType, url, httpMethod, request, httpHeaders, responseType);
            }
        } catch (CallNotPermittedException e) {
            log.warn("CircuitBreaker {} is OPEN.", circuitBreakerName);
            throw e;
        } catch (HttpStatusCodeException ex) {
            log.error("HttpStatusCodeException: {}, logType: {}, url: {}", ex.getMessage(), LogType.RESPONSE, url);
            if (ex instanceof HttpServerErrorException) throw ex;
        }
        return defaultResponse;
    }

    public <T> T doRequest(
            String serviceName,
            RestTemplateType restTemplateType,
            String url,
            HttpMethod httpMethod,
            Object request,
            HttpHeaders httpHeaders,
            ParameterizedTypeReference<T> responseType
    ) {
        log.info("Try call url {}", url);
        String circuitBreakerName = "CB-" + serviceName;
        try {
            if (isCircuitBreakerEnabled()) {
                CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(circuitBreakerName);
                return circuitBreaker.executeSupplier(() -> executeRequest(restTemplateType, url, httpMethod, request, httpHeaders, responseType));
            } else {
                return executeRequest(restTemplateType, url, httpMethod, request, httpHeaders, responseType);
            }
        } catch (CallNotPermittedException e) {
            log.warn("CircuitBreaker {} is OPEN.", circuitBreakerName);
            throw e;
        } catch (HttpClientErrorException e) {
            throw new BadRequestException(e.getResponseBodyAsString());
        } catch (HttpServerErrorException e) {
            throw new ServiceUnavailableException(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            throw new ServiceUnavailableException(serviceName);
        } catch (Exception e) {
            SentryUtils.captureException(e);
            throw new BadRequestException(e.getMessage());
        }
    }

    public ResponseEntity<Resource> doRequest(
            String serviceName,
            RestTemplateType restTemplateType,
            String url,
            HttpMethod httpMethod,
            Object request,
            HttpHeaders httpHeaders
    ) {
        String circuitBreakerName = "CB-" + serviceName;
        try {
            if (isCircuitBreakerEnabled()) {
                CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(circuitBreakerName);
                return circuitBreaker.executeSupplier(() -> restTemplate(restTemplateType).exchange(
                        url,
                        httpMethod,
                        new HttpEntity<>(request, httpHeaders),
                        Resource.class
                ));
            } else {
                return restTemplate(restTemplateType)
                        .exchange(
                                url,
                                httpMethod,
                                new HttpEntity<>(request, httpHeaders),
                                Resource.class
                        );
            }

        } catch (CallNotPermittedException e) {
            log.warn("CircuitBreaker {} is OPEN.", circuitBreakerName);
            throw e;
        } catch (HttpClientErrorException e) {
            throw new BadRequestException(e.getResponseBodyAsString());
        } catch (HttpServerErrorException e) {
            throw new ServiceUnavailableException(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            throw new ServiceUnavailableException(serviceName);
        } catch (Exception e) {
            SentryUtils.captureException(e);
            throw new BadRequestException(e.getMessage());
        }
    }

    public <T> T doRequestWithStatusCodeInResponse(
            String serviceName,
            RestTemplateType restTemplateType,
            String url,
            HttpMethod httpMethod,
            Object request,
            HttpHeaders httpHeaders,
            ParameterizedTypeReference<T> responseType
    ) throws RestClientException {
        String circuitBreakerName = "CB-" + serviceName;
        try {
            if (isCircuitBreakerEnabled()) {
                CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(circuitBreakerName);
                return circuitBreaker.executeSupplier(() -> executeRequest(restTemplateType, url, httpMethod, request, httpHeaders, responseType));
            } else {
                return executeRequest(restTemplateType, url, httpMethod, request, httpHeaders, responseType);
            }
        } catch (CallNotPermittedException e) {
            log.warn("CircuitBreaker {} is OPEN.", circuitBreakerName);
            throw e;
        } catch (HttpStatusCodeException ex) {
            log.error("HttpStatusCodeException: {}, logType: {}, url: {}", ex.getMessage(), LogType.RESPONSE, url);
            throw ex;
        }
    }

    public enum RestTemplateType {
        FIVE, TEN, FIFTEEN, SIXTY
    }

    public RestTemplate restTemplate(RestTemplateType restTemplateType) {
        switch (restTemplateType) {
            case FIVE:
                return restTemplate5;
            case TEN:
                return restTemplate10;
            case SIXTY:
                return restTemplate60;
            default:
                return restTemplate15;
        }
    }

    private <T> T executeRequest(RestTemplateType restTemplateType, String url, HttpMethod httpMethod,
                                 Object request, HttpHeaders httpHeaders, ParameterizedTypeReference<T> responseType) {
        ResponseEntity<T> response = restTemplate(restTemplateType).exchange(url, httpMethod,
                new HttpEntity<>(request, httpHeaders),
                responseType);
        return response.getBody();
    }

    private <T> ResponseEntity<T> executeRequestFull(
            RestTemplateType restTemplateType,
            String url,
            HttpMethod httpMethod,
            Object request,
            HttpHeaders httpHeaders,
            ParameterizedTypeReference<T> responseType
    ) {
        return restTemplate(restTemplateType).exchange(
                url,
                httpMethod,
                new HttpEntity<>(request, httpHeaders),
                responseType
        );
    }

    boolean isCircuitBreakerEnabled() {
        return true;
    }

}
