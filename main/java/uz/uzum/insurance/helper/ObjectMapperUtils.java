package uz.uzum.insurance.helper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import uz.uzum.insurance.exception.BadRequestException;
import uz.uzum.insurance.exception.ObjectMapperException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.Optional;

@Component
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ObjectMapperUtils {
    private static ObjectMapper objectMapper;

    /**
     * Implementation of convertValue() method of ObjectMapper
     */
    public static <T> T convertValue(Object fromValue, TypeReference<T> toValueTypeRef) {
        return objectMapper.convertValue(fromValue, toValueTypeRef);
    }

    public static ObjectNode createObjectNode() {
        return objectMapper.createObjectNode();
    }

    @Autowired
    public void setObjectMapper(@Qualifier(value = "objectMapperForUtils") ObjectMapper objectMapper) {
        ObjectMapperUtils.objectMapper = objectMapper;
    }

    public static ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    /**
     * Implementation of readValue() method of ObjectMapper
     */
    public static <T> T readValue(@Nullable String content, Class<T> clazz) {
        try {
            return objectMapper.readValue(content, clazz);
        } catch (Exception e) {
            SentryUtils.captureException(e);
            throw new ObjectMapperException(e.getMessage());
        }
    }

    public static <T> T readValueOrNull(@Nullable String content, Class<T> clazz) {
        try {
            return objectMapper.readValue(content, clazz);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Implementation of readValue() method of ObjectMapper
     */
    public static <T> T readValue(String content, TypeReference<T> typeReference) {
        try {
            if (!StringUtils.hasText(content)) {
                Class<?> clazz = objectMapper.getTypeFactory().constructType(typeReference).getRawClass();
                return (T) clazz.getDeclaredConstructor().newInstance();
            }
            return objectMapper.readValue(content, typeReference);
        } catch (IOException e) {
            SentryUtils.captureException(e);
            throw new ObjectMapperException(e.getMessage());
        } catch (Exception e) {
            throw new BadRequestException("Failed to create empty instance for type: " + typeReference.getType());
        }
    }

    /**
     * Implementation of writeValueAsString() method of ObjectMapper
     */
    public static String writeValueAsString(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            SentryUtils.captureException(e);
            throw new ObjectMapperException(e.getMessage());
        }
    }

    public static String writeValueAsStringSafe(Object object) {
        try {
            return writeValueAsString(object);
        } catch (Exception e) {
            return object.toString();
        }
    }

    /**
     * Implementation of readTree() method of ObjectMapper
     */
    public static JsonNode readTree(@Nullable String content) {
        try {
            return Objects.isNull(content) ? objectMapper.createObjectNode() : objectMapper.readTree(content);
        } catch (JsonProcessingException e) {
            SentryUtils.captureException(e);
            throw new ObjectMapperException(e.getMessage());
        }
    }

    /**
     * Implementation of readTree() method of ObjectMapper
     */
    public static JsonNode readTree(@Nullable byte[] content) {
        try {
            return Objects.isNull(content) ? objectMapper.createObjectNode() : objectMapper.readTree(content);
        } catch (IOException e) {
            SentryUtils.captureException(e);
        }
        return null;
    }

    public static JsonNode readTree(@Nullable InputStream content) {
        try {
            return Objects.isNull(content) ? objectMapper.createObjectNode() : objectMapper.readTree(content);
        } catch (IOException e) {
            SentryUtils.captureException(e);
        }
        return null;
    }

    public static <T> Optional<T> checkForMapping(String json, Class<T> classType) {
        try {
            return Optional.of(readValue(json, classType));
        } catch (Exception ex) {
            SentryUtils.captureException(ex);
            return Optional.empty();
        }
    }

    public static JsonNode createJsonNode(String key, String value) {
        ObjectNode jsonNode = objectMapper.createObjectNode();
        jsonNode.put(key, value);
        return jsonNode;
    }

}
