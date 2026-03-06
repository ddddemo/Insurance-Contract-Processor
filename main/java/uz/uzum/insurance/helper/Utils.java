package uz.uzum.insurance.helper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.constraints.NotNull;
import lombok.experimental.UtilityClass;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.text.MessageFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Base64;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;
import java.util.UUID;
import java.util.regex.Pattern;

@UtilityClass
public class Utils {

    public static String generateURI(String baseURL, String path, String paramKey, Object paramValue) {
        return UriComponentsBuilder.fromHttpUrl(baseURL)
                .path(path)
                .queryParam(paramKey, paramValue)
                .build()
                .toString();
    }

    public static String generateURI(String baseURL, String path) {
        return generateURI(baseURL, path, (MultiValueMap<String, String>) null);
    }

    public static String generateURI(String baseURL, @NonNull String path, MultiValueMap<String, String> params) {
        return UriComponentsBuilder.fromHttpUrl(baseURL)
                .path(path)
                .queryParams(params)
                .build()
                .toString();
    }

    public static String generateURI(
            @NonNull String baseURL,
            @NonNull String path,
            @Nullable MultiValueMap<String, String> queryParams,
            @NonNull Map<String, String> pathVariables
    ) {
        return UriComponentsBuilder.fromHttpUrl(baseURL)
                .path(path)
                .queryParams(queryParams)
                .buildAndExpand(pathVariables)
                .toString();
    }

    public static String generateURI(String baseURL, Map<String, String> params) {
        return generateURI(baseURL, map2MultiValueMap(params));
    }

    public static String generateURI(String baseURL, MultiValueMap<String, String> params) {
        return UriComponentsBuilder.fromHttpUrl(baseURL)
                .queryParams(params)
                .build()
                .toString();
    }

    public static String generateURI(String baseURL, String path, Map<String, String> params) {
        return generateURI(baseURL, path, map2MultiValueMap(params));
    }

    private static MultiValueMap<String, String> map2MultiValueMap(Map<String, String> map) {
        MultiValueMap<String, String> result = new LinkedMultiValueMap<>();
        map.forEach(result::add);
        return result;
    }

}

