package uz.uzum.insurance.insuranceexternalprocessor;

import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import uz.uzum.insurance.common.ResponseData;
import uz.uzum.insurance.common.RestTemplateWrapper;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class InsuranceExternalProcessorClient {
    private final RestTemplateWrapper restTemplateWrapper;
    private final InsuranceExternalProcessorProperties properties;
    private final HttpHeaders headers = new HttpHeaders();

    private static final String INSURANCE_EXTERNAL_PROCESSOR = "INSURANCE_EXTERNAL_PROCESSOR";

    public ResponseData<VehicleSyncResponse> syncVehicles(VehicleSyncRequest request) {
        String url = UriComponentsBuilder.fromUriString(properties.baseUrl())
                .path(properties.vehiclesSync())
                .build()
                .toString();

        return restTemplateWrapper.doRequest(
                INSURANCE_EXTERNAL_PROCESSOR,
                RestTemplateWrapper.RestTemplateType.FIFTEEN,
                url,
                HttpMethod.PUT,
                request,
                headers,
                new ParameterizedTypeReference<>() {
                });
    }

    public ResponseData<ProviderPersonResponse> getProviderPerson(LocalDate birthDate,
                                                                  String passportSeries,
                                                                  String passportNumber) {
        String url = UriComponentsBuilder.fromUriString(properties.baseUrl())
                .path(properties.providerPerson())
                .queryParam("birthDate", birthDate)
                .queryParam("passportSeries", passportSeries)
                .queryParam("passportNumber", passportNumber)
                .build()
                .toString();

        return restTemplateWrapper.doRequest(
                INSURANCE_EXTERNAL_PROCESSOR,
                RestTemplateWrapper.RestTemplateType.FIFTEEN,
                url,
                HttpMethod.GET,
                null,
                headers,
                new ParameterizedTypeReference<>() {
                });
    }

    public ResponseData<ProviderDriverLicenceResponse> getProviderDriverLicence(String pinfl,
                                                                  String passportSeries,
                                                                  String passportNumber) {
        String url = UriComponentsBuilder.fromUriString(properties.baseUrl())
                .path(properties.providerDriverLicence())
                .queryParam("pinfl", pinfl)
                .queryParam("passportSeries", passportSeries)
                .queryParam("passportNumber", passportNumber)
                .build()
                .toString();

        return restTemplateWrapper.doRequest(
                INSURANCE_EXTERNAL_PROCESSOR,
                RestTemplateWrapper.RestTemplateType.FIFTEEN,
                url,
                HttpMethod.GET,
                null,
                headers,
                new ParameterizedTypeReference<>() {
                });
    }

    public ResponseData<ProviderKbmResponse> getProviderKbm(String pinfl) {
        String url = UriComponentsBuilder.fromUriString(properties.baseUrl())
                .path(properties.providerDriverKbm())
                .queryParam("pinfl", pinfl)
                .build()
                .toString();

        return restTemplateWrapper.doRequest(
                INSURANCE_EXTERNAL_PROCESSOR,
                RestTemplateWrapper.RestTemplateType.FIFTEEN,
                url,
                HttpMethod.GET,
                null,
                headers,
                new ParameterizedTypeReference<>() {
                });
    }

    public ResponseData<ProviderPolicyResponse> getPolicy(String orderId) {
        String url = UriComponentsBuilder.fromUriString(properties.baseUrl())
                .path(properties.osagoRequestPolicy())
                .queryParam("orderId", orderId)
                .build()
                .toString();

        return restTemplateWrapper.doRequest(
                INSURANCE_EXTERNAL_PROCESSOR,
                RestTemplateWrapper.RestTemplateType.FIFTEEN,
                url,
                HttpMethod.GET,
                null,
                headers,
                new ParameterizedTypeReference<>() {
                });
    }

    public ResponseData<CalculateResponse> calculate(OsagoRequestCalculateExternal request
                                                          ) {
        String url = UriComponentsBuilder.fromHttpUrl(properties.baseUrl())
                .path(properties.osagoRequestCalculate())
                .build()
                .toString();
        return restTemplateWrapper.doRequest(
                INSURANCE_EXTERNAL_PROCESSOR,
                RestTemplateWrapper.RestTemplateType.FIFTEEN,
                url,
                HttpMethod.PUT,
                request,
                headers,
                new ParameterizedTypeReference<>() {
                });

    }

    public ResponseData<CreateContractResponse> createContract(
            CreateContractOsagoRequest request
    ) {
        String url = UriComponentsBuilder.fromHttpUrl(properties.baseUrl())
                .path(properties.osagoRequestContract())
                .build()
                .toString();
        return restTemplateWrapper.doRequest(
                INSURANCE_EXTERNAL_PROCESSOR,
                RestTemplateWrapper.RestTemplateType.FIFTEEN,
                url,
                HttpMethod.POST,
                request,
                headers,
                new ParameterizedTypeReference<>() {
                });

    }
}
