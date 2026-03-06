package uz.uzum.insurance.osagorequest;

import org.junit.jupiter.api.Test;
import uz.uzum.insurance.exception.OsagoDataIncompleteException;
import uz.uzum.insurance.insuranceexternalprocessor.CreateContractResponse;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class OsagoRequestTest {

    @Test
    void validateContractSuccess() {
        OsagoRequest request = validRequest();

        assertThatCode(request::validateContract)
                .doesNotThrowAnyException();
    }

    @Test
    void validateContractErrorRequiredFieldMissing() {
        OsagoRequest request = validRequest();
        request.setStartDate(null);

        assertThatThrownBy(request::validateContract)
                .isInstanceOf(OsagoDataIncompleteException.class);
    }

    @Test
    void validateContractErrorOwnerFieldMissing() {
        OsagoRequest request = validRequest();
        request.setOwnerOrgInn(null);
        request.setOwnerPinfl(null);
        request.setOwnerPassportSeries(null);
        request.setOwnerPassportNumber(null);

        assertThatThrownBy(request::validateContract)
                .isInstanceOf(OsagoDataIncompleteException.class);
    }

    @Test
    void validateContractErrorOwnerFieldTogether() {
        OsagoRequest request = validRequest();

        request.setOwnerOrgInn("123456789");
        request.setOwnerPinfl("31903912134659");

        assertThatThrownBy(request::validateContract)
                .isInstanceOf(OsagoDataIncompleteException.class);
    }

    @Test
    void markContracted() {

        OsagoRequest request = validRequest();

        CreateContractResponse result =
                new CreateContractResponse(100L, "uuid-123", false, "");

        request.markContracted(result);

        assertThat(request.getStatus())
                .isEqualTo(OsagoRequestStatus.CONTRACT);

        assertThat(request.getContractId())
                .isEqualTo("100");

        assertThat(request.getTransactionId())
                .isEqualTo("uuid-123");
    }


    private OsagoRequest validRequest() {

        OsagoRequest request = new OsagoRequest();

        request.setStatus(OsagoRequestStatus.DRAFT);
        request.setStartDate(Instant.now());
        request.setPeriodId(1L);
        request.setAmountUzs(BigDecimal.valueOf(300_000));

        request.setApplicantPhoneNumber("998901234567");
        request.setPlateNumber("01X123XX");
        request.setTechPassportSeries("AAF");
        request.setTechPassportNumber("1234567");

        request.setApplicantPinfl("31903912134659");
        request.setApplicantPassportSeries("AB");
        request.setApplicantPassportNumber("1234567");

        request.setOwnerOrgInn("200058017");

        return request;
    }
}
