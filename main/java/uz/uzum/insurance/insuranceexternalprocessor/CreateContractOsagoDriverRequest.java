package uz.uzum.insurance.insuranceexternalprocessor;

import java.time.LocalDate;

public record CreateContractOsagoDriverRequest(
        String passportSeries,
        String passportNumber,
        String pinfl,
        String licenseSeries,
        String licenseNumber,
        LocalDate licenseIssueDate,
        String relative
) {
}
