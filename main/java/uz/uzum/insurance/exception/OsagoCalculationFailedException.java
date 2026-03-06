package uz.uzum.insurance.exception;

public class OsagoCalculationFailedException extends RuntimeException {
    public OsagoCalculationFailedException() {
        super();
    }

    public static OsagoCalculationFailedException newInstance() {
        return new OsagoCalculationFailedException();
    }
}
