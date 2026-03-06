package uz.uzum.insurance.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.core5.util.Timeout;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.http.converter.xml.MappingJackson2XmlHttpMessageConverter;
import org.springframework.web.client.RestTemplate;
import uz.uzum.insurance.common.logging.RestTemplateLoggingCustomizer;

import java.time.Duration;

import static java.time.Duration.ofSeconds;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class RestTemplateConfig {

    private final SSLConnectionSocketFactory sslConnectionSocketFactory;
    private final RestTemplateLoggingCustomizer restTemplateLoggingCustomizer;

    @Qualifier("restTemplateObjectMapper")
    private final ObjectMapper objectMapper;

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder restTemplateBuilder) {
        return create(restTemplateBuilder, ofSeconds(60), ofSeconds(5));
    }

    @Bean("restTemplate60")
    public RestTemplate operationRestTemplate(RestTemplateBuilder restTemplateBuilder) {
        return create(restTemplateBuilder, ofSeconds(60), ofSeconds(5));
    }

    @Bean("restTemplate15")
    public RestTemplate processingRestTemplate2(RestTemplateBuilder restTemplateBuilder) {
        return create(restTemplateBuilder, ofSeconds(15), ofSeconds(5));
    }

    @Bean("restTemplate10")
    public RestTemplate processingRestTemplate(RestTemplateBuilder restTemplateBuilder) {
        return create(restTemplateBuilder, ofSeconds(10), ofSeconds(5));
    }

    @Bean("restTemplate5")
    public RestTemplate informationRestTemplate(RestTemplateBuilder restTemplateBuilder) {
        return create(restTemplateBuilder, ofSeconds(5), ofSeconds(2));
    }

    @Bean("smsRestTemplate")
    public RestTemplate smsRestTemplate(RestTemplateBuilder restTemplateBuilder) {
        return create(restTemplateBuilder, ofSeconds(10), ofSeconds(10));
    }

    private RestTemplate create(RestTemplateBuilder restTemplateBuilder, Duration readTimeout,
                                Duration connectionTimeout) {

        return restTemplateBuilder.requestFactory(() -> requestFactory(readTimeout, connectionTimeout))
                .additionalCustomizers(restTemplateLoggingCustomizer)
                .additionalCustomizers(restTemplate -> {
                    restTemplate.getMessageConverters()
                            .removeIf(MappingJackson2XmlHttpMessageConverter.class::isInstance);

                    restTemplate.getMessageConverters().stream()
                            .filter(MappingJackson2HttpMessageConverter.class::isInstance)
                            .findFirst()
                            .ifPresent(c -> ((MappingJackson2HttpMessageConverter) c)
                                    .setObjectMapper(objectMapper));
                })
                .build();
    }


    private HttpComponentsClientHttpRequestFactory requestFactory(Duration readTimeout, Duration connectionTimeout) {
        try {
            PoolingHttpClientConnectionManager connectionManager = buildConnectionManager(readTimeout, connectionTimeout);
            CloseableHttpClient httpClient = buildHttpClient(connectionManager, connectionTimeout);
            return new HttpComponentsClientHttpRequestFactory(httpClient);
        } catch (Exception e) {
            log.error("Error creating request factory, {}'", e.getMessage(), e);
            return new HttpComponentsClientHttpRequestFactory();
        }
    }

    private PoolingHttpClientConnectionManager buildConnectionManager(Duration readTimeout, Duration connectionTimeout) {
        return PoolingHttpClientConnectionManagerBuilder.create()
                .setSSLSocketFactory(sslConnectionSocketFactory)
                .setMaxConnTotal(500)
                .setMaxConnPerRoute(50)
                .setConnectionConfigResolver(route -> ConnectionConfig.custom()
                        .setSocketTimeout(Timeout.ofMilliseconds(readTimeout.toMillis()))
                        .setConnectTimeout(Timeout.ofMilliseconds(connectionTimeout.toMillis()))
                        .setValidateAfterInactivity(Timeout.ofSeconds(10))
                        .setTimeToLive(Timeout.ofSeconds(60))
                        .build())
                .build();
    }

    private CloseableHttpClient buildHttpClient(PoolingHttpClientConnectionManager connectionManager, Duration connectionTimeout) {
        RequestConfig defaultRequestConfig = RequestConfig.custom()
                .setConnectionRequestTimeout(Timeout.ofMilliseconds(connectionTimeout.toMillis()))
                .build();

        return HttpClients.custom()
                .setConnectionManager(connectionManager)
                .setDefaultRequestConfig(defaultRequestConfig)
                .evictExpiredConnections()
                .evictIdleConnections(Timeout.ofSeconds(30))
                .build();
    }

}
