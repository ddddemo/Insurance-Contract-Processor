package uz.uzum.insurance.common;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import uz.uzum.insurance.message.MessageService;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.FAILED_DEPENDENCY;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.OK;

@Service
@RequiredArgsConstructor
public class MessageSingleton {
    private final MessageService messageService;

    public static ResponseEntity<ResponseData<ResponseMessage>> prepareResponse(String message, HttpStatus status) {
        ResponseData<ResponseMessage> response = status.is2xxSuccessful()
                ? new ResponseData<>(new ResponseMessage(message))
                : new ResponseData<>(null, message);
        return new ResponseEntity<>(response, status);
    }


    public ResponseEntity<ResponseData<ResponseMessage>> success() {
        return prepareResponse("success", OK);
    }

    public ResponseEntity<ResponseData<ResponseMessage>> badRequestError(String message) {
        return prepareResponse(messageService.getMessage(message), BAD_REQUEST);
    }

    public ResponseEntity<ResponseData<ResponseMessage>> userDateError() {
        return prepareResponse(messageService.getMessage("osago.user_data_error"), FAILED_DEPENDENCY);
    }

    public ResponseEntity<ResponseData<ResponseMessage>> vehicleNotFoundError() {
        return prepareResponse(messageService.getMessage("osago.vehicle_not_found"), FAILED_DEPENDENCY);
    }

    public ResponseEntity<ResponseData<ResponseMessage>> osagoCalculationFailedError() {
        return prepareResponse(messageService.getMessage("osago.calculation_failed"), FAILED_DEPENDENCY);
    }

    public ResponseEntity<ResponseData<ResponseMessage>> generalError(String message, HttpStatus httpStatus) {
        return prepareResponse(messageService.getMessage(message), httpStatus);
    }

    public ResponseEntity<ResponseData<ResponseMessage>> vehicleConflict() {
        return prepareResponse(messageService.getMessage("osago.vehicle_conflict"), CONFLICT);
    }


    public ResponseEntity<ResponseData<ResponseMessage>> osagoNotFoundError() {
        return prepareResponse(messageService.getMessage("osago.not_found"), NOT_FOUND);
    }


}
