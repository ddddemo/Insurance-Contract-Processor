package uz.uzum.insurance.insonline.dto;

public record GetVehicleRequrest(
        String techPassportSeria,
        String techPassportNumber,
        String govNumber
) {
}
