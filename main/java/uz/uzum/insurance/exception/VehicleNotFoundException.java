package uz.uzum.insurance.exception;

public class VehicleNotFoundException extends RuntimeException {
    public VehicleNotFoundException() {
        super();
    }

    public static VehicleNotFoundException newInstance() {
        return new VehicleNotFoundException();
    }
}
