package uz.uzum.insurance.insuranceexternalprocessor;

public record CreateContractResponse(
        Long contractId,
        String transactionId,
        boolean hasError,
        String errorMessage
) {}
