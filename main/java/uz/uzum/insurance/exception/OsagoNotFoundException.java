package uz.uzum.insurance.exception;

public class OsagoNotFoundException extends RuntimeException {
    public OsagoNotFoundException() {
        super();
    }

    public static OsagoNotFoundException newInstance() {
        return new OsagoNotFoundException();
    }
}
