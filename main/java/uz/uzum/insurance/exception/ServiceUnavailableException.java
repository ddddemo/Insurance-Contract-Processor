package uz.uzum.insurance.exception;

public class ServiceUnavailableException extends RuntimeException {
    public ServiceUnavailableException() {

    }
    public ServiceUnavailableException(String message) {
        super(message);
    }
}
