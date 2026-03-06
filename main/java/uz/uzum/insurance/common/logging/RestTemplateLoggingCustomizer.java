package uz.uzum.insurance.common.logging;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.client.RestTemplateCustomizer;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class RestTemplateLoggingCustomizer implements RestTemplateCustomizer {

    private final RestTemplateLoggingInterceptor loggingInterceptor;

    @Override
    public void customize(RestTemplate restTemplate) {
        List<ClientHttpRequestInterceptor> interceptors = new ArrayList<>(restTemplate.getInterceptors());

        if (!interceptors.contains(loggingInterceptor)) {
            interceptors.add(loggingInterceptor);
            restTemplate.setInterceptors(interceptors);
        }
    }
}
