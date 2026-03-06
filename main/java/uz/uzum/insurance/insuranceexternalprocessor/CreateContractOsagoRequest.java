package uz.uzum.insurance.insuranceexternalprocessor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CreateContractOsagoRequest(
        String applicantPinfl,
        String applicantPassportSeries,
        String applicantPassportNumber,
        String ownerPinfl,
        String ownerPassportSeries,
        String ownerPassportNumber,
        String ownerOrgInn,
        String applicantPhoneNumber,
        Instant startDate,
        Long periodId,
        BigDecimal amountUzs,
        boolean limited,
        String techPassportSeries,
        String techPassportNumber,
        String plateNumber,
        List<CreateContractOsagoDriverRequest> drivers
        ) {

}
