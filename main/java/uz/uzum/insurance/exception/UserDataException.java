package uz.uzum.insurance.exception;

public class UserDataException extends RuntimeException {
    public UserDataException(String message) {
        super(message);
    }

    public UserDataException() {
        super();
    }

    public static UserDataException newInstance(String message) {
        return new UserDataException(message);
    }
}
