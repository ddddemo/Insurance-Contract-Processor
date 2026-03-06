package uz.uzum.insurance.exception;

public class OsagoContractCreationErrorException extends RuntimeException {
    public OsagoContractCreationErrorException() {
        super();
    }

    public static OsagoContractCreationErrorException newInstance() {
        return new OsagoContractCreationErrorException();
    }
}
