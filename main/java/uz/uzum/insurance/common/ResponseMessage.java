package uz.uzum.insurance.common;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResponseMessage {
    private String message;

    public static ResponseMessage message(final String message) {
        return new ResponseMessage(message);
    }

    public static ResponseMessage message(final Object object) {
        return message(object.toString());
    }
}
