package uz.uzum.insurance.insuranceexternalprocessor;

import java.math.BigDecimal;

public record CalculateResponse(
        BigDecimal insuranceLiability,
        boolean hasError,
        String errorMessage) {
}
