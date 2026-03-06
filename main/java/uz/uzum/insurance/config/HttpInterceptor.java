package uz.uzum.insurance.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.AsyncHandlerInterceptor;
import uz.uzum.insurance.common.MessageSingleton;
import uz.uzum.insurance.common.ThreadLocalSingleton;
import uz.uzum.insurance.jwks.DocumentDto;
import uz.uzum.insurance.jwks.JwtTokenService;
import uz.uzum.insurance.jwks.User;
import uz.uzum.insurance.message.Lang;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.springframework.http.HttpStatus.FORBIDDEN;

@Slf4j
@Component
public class HttpInterceptor implements AsyncHandlerInterceptor {
    private final JwtTokenService jwtTokenService;
    public static final String HEADER_NAME = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String LANG_NAME = "lang";

    private static final Set<String> allowedMethodsWithoutToken = Set.of(
            "/swagger",
            "/v3/api-docs",
            "/actuator",
            "/actuator/health",
            "/actuator/info",
            "/actuator/prometheus",
            "/api/jwt/jwks"
    );

    public HttpInterceptor(@Lazy JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        if (isAllowedWithoutToken(request)) {
            return true;
        }

        var authHeader = request.getHeader(HEADER_NAME);
        if (StringUtils.isEmpty(authHeader) || !StringUtils.startsWith(authHeader, BEARER_PREFIX)) {
            AbstractFilter.errorResponse(response, MessageSingleton.prepareResponse("access.denied", FORBIDDEN));
            return false;
        }

        var jwtToken = authHeader.substring(BEARER_PREFIX.length());
        Optional<User> user = Optional.of(new User("customerId", "pinfl", "phone", List.of(new DocumentDto("serial", "number", 3L, LocalDate.MAX))));
        //Optional<User> user = jwtTokenService.getCustomerId(jwtToken);

        if (user.isEmpty()) {
            AbstractFilter.errorResponse(response, MessageSingleton.prepareResponse("access.denied", FORBIDDEN));
            return false;
        }
        log.info("user: pinfl:" + user.get().pinfl() + " phone:" + user.get().phone() + " customerId:" + user.get().customerId());
        ThreadLocalSingleton.setUser(user.get());
        ThreadLocalSingleton.setLang(getLang(request));

        return true;
    }

    public static boolean isAllowedWithoutToken(HttpServletRequest request) {
        return allowedMethodsWithoutToken.stream()
                .anyMatch(allowedUrl -> request.getRequestURI().startsWith(allowedUrl));

    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable Exception ex) {
        ThreadLocalSingleton.remove();
    }

    private Lang getLang(HttpServletRequest request) {
        if (!StringUtils.isBlank(request.getHeader(LANG_NAME))) {
            return Lang.valueOf(request.getHeader(LANG_NAME));
        }
        return Lang.RU;
    }

}
