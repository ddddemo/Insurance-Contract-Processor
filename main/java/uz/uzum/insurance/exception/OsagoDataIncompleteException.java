package uz.uzum.insurance.exception;

public class OsagoDataIncompleteException extends RuntimeException {
    public OsagoDataIncompleteException() {
        super();
    }

    public static OsagoDataIncompleteException newInstance() {
        return new OsagoDataIncompleteException();
    }
}
