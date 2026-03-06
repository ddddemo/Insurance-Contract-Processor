package uz.uzum.insurance.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.io.IOException;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class AbstractFilter {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public static void errorResponse(HttpServletResponse response, ResponseEntity<?> responseData) throws IOException {
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.setStatus(responseData.getStatusCodeValue());
        response.getWriter().print(OBJECT_MAPPER.writeValueAsString(responseData.getBody()));
    }

}
