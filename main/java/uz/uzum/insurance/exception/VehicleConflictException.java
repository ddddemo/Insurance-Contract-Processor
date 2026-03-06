package uz.uzum.insurance.exception;

public class VehicleConflictException extends RuntimeException {
    public VehicleConflictException(String message) {
        super(message);
    }

    public static VehicleConflictException newInstance(String message) {
        return new VehicleConflictException(message);
    }
}
