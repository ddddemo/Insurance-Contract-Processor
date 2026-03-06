package uz.uzum.insurance.exception;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import uz.uzum.insurance.common.MessageSingleton;
import uz.uzum.insurance.common.ResponseData;
import uz.uzum.insurance.common.ResponseMessage;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.FAILED_DEPENDENCY;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private final MessageSingleton messageSingleton;

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ResponseData<ResponseMessage>> handleBadRequestException(final BadRequestException ex) {
        log.warn("Exception: ", ex);
        return messageSingleton.badRequestError(ex.getMessage());
    }
    @ExceptionHandler(UserDataException.class)
    public ResponseEntity<ResponseData<ResponseMessage>> handleUserDataException(final UserDataException ex) {
        log.warn("Exception: ", ex);
        return messageSingleton.userDateError();
    }

    @ExceptionHandler(VehicleNotFoundException.class)
    public ResponseEntity<ResponseData<ResponseMessage>> handleVehicleNotFoundException(final VehicleNotFoundException ex) {
        log.warn("Exception: ", ex);
        return messageSingleton.vehicleNotFoundError();
    }

    @ExceptionHandler(OsagoCalculationFailedException.class)
    public ResponseEntity<ResponseData<ResponseMessage>> handleOsagoCalculationFailedException(final OsagoCalculationFailedException ex) {
        log.warn("Exception: ", ex);
        return messageSingleton.osagoCalculationFailedError();
    }

    @ExceptionHandler(OsagoDataIncompleteException.class)
    public ResponseEntity<ResponseData<ResponseMessage>> handleOsagoDataIncompleteException(final OsagoDataIncompleteException ex) {
        log.warn("Exception: ", ex);
        return messageSingleton.generalError("osago.data_incomplete", INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(OsagoContractCreationErrorException.class)
    public ResponseEntity<ResponseData<ResponseMessage>> handleOsagoContractCreationErrorException(final OsagoContractCreationErrorException ex) {
        log.warn("Exception: ", ex);
        return messageSingleton.generalError("osago.contract_creation_error", FAILED_DEPENDENCY);
    }

    @ExceptionHandler(VehicleErrorException.class)
    public ResponseEntity<ResponseData<ResponseMessage>> handleVehicleErrorException(final VehicleErrorException ex) {
        log.warn("Exception VehicleErrorException: ", ex.getMessage());
        return messageSingleton.generalError("osago.vehicle_error", FAILED_DEPENDENCY);
    }

    @ExceptionHandler(VehicleNeedInfoException.class)
    public ResponseEntity<ResponseData<ResponseMessage>> handleVehicleNeedInfoException(final VehicleNeedInfoException ex) {
        log.warn("Exception: ", ex);
        return messageSingleton.generalError("osago.vehicle_owner_need_info", FORBIDDEN);
    }

    @ExceptionHandler(OwnerErrorException.class)
    public ResponseEntity<ResponseData<ResponseMessage>> handleOwnerErrorException(final OwnerErrorException ex) {
        log.warn("Exception: ", ex);
        return messageSingleton.generalError("osago.owner_error", FAILED_DEPENDENCY);
    }

    @ExceptionHandler(OwnerNotFoundException.class)
    public ResponseEntity<ResponseData<ResponseMessage>> handleOwnerNotFoundException(final OwnerNotFoundException ex) {
        log.warn("Exception OwnerNotFoundException: {}", ex.getMessage(), ex);
        return messageSingleton.generalError("osago.owner_not_found", FORBIDDEN);
    }

    @ExceptionHandler(LicenseMissmatchException.class)
    public ResponseEntity<ResponseData<ResponseMessage>> handleLicenseMissmatchExceptionException(final LicenseMissmatchException ex) {
        log.warn("Exception LicenseMissmatchException: {}", ex.getMessage(), ex);
        return messageSingleton.generalError("osago.license_missmatch", FAILED_DEPENDENCY);
    }

    @ExceptionHandler(DriverNotFoundException.class)
    public ResponseEntity<ResponseData<ResponseMessage>> handleDriverNotFoundExceptionException(final DriverNotFoundException ex) {
        log.warn("Exception DriverNotFoundException: ", ex);
        return messageSingleton.generalError("osago.driver_not_found", NOT_FOUND);
    }

    @ExceptionHandler(DriverErrorException.class)
    public ResponseEntity<ResponseData<ResponseMessage>> handleDriverErrorExceptionException(final DriverErrorException ex) {
        log.warn("Exception DriverErrorException: {}", ex.getMessage(), ex);
        return messageSingleton.generalError("osago.driver_error", FAILED_DEPENDENCY);
    }

    @ExceptionHandler(LicenceErrorException.class)
    public ResponseEntity<ResponseData<ResponseMessage>> handleLicenceErrorException(final LicenceErrorException ex) {
        log.warn("Exception LicenceErrorException: {}", ex.getMessage(), ex);
        return messageSingleton.generalError("osago.license_error", FAILED_DEPENDENCY);
    }

    @ExceptionHandler(LicenceNotFoundException.class)
    public ResponseEntity<ResponseData<ResponseMessage>> handleLicenceNotFoundException(final LicenceNotFoundException ex) {
        log.warn("Exception LicenceErrorException: ", ex);
        return messageSingleton.generalError("osago.license_not_found", FAILED_DEPENDENCY);
    }

    @ExceptionHandler(DriverExistsException.class)
    public ResponseEntity<ResponseData<ResponseMessage>> handleDreverNorExistsException(final DriverExistsException ex) {
        log.warn("Exception DriverNorExistsException: ", ex);
        return messageSingleton.generalError("osago.driver_exists", BAD_REQUEST);
    }

    @ExceptionHandler(VehicleConflictException.class)
    public ResponseEntity<ResponseData<ResponseMessage>> handleVehicleConflictException() {
        return messageSingleton.vehicleConflict();
    }

    @ExceptionHandler(OsagoNotFoundException.class)
    public ResponseEntity<ResponseData<ResponseMessage>> handleOsagoNotFoundExceptionException() {
        return messageSingleton.osagoNotFoundError();
    }
}
