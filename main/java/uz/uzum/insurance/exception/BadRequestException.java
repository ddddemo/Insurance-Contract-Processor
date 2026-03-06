package uz.uzum.insurance.exception;

public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }

    public static BadRequestException newInstance(String message) {
        return new BadRequestException(message);
    }
}
