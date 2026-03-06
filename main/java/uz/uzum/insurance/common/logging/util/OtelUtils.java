package uz.uzum.insurance.common.logging.util;

import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import lombok.experimental.UtilityClass;
import org.springframework.lang.NonNull;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

@UtilityClass
public final class OtelUtils {

    private static final String EXCEPTION_STACKTRACE_ATTR = "exception.stacktrace";

    public boolean hasStacktraceException(@NonNull Attributes attr) {
        return Objects.nonNull(getStacktraceException(attr));
    }

    public String getStacktraceException(@NonNull Attributes attr) {
        return attr.get(AttributeKey.stringKey(EXCEPTION_STACKTRACE_ATTR));
    }

    public String[] getStacktraceExceptionSplitByLine(@NonNull Attributes atr) {
        return getStacktraceException(atr).split("\\n");
    }

    public String collectArrayToString(@NonNull String[] stacktraceExceptionVals) {
        return Arrays.stream(cutArrayMoreThan15Line(stacktraceExceptionVals))
                .map(String::toString)
                .collect(Collectors.joining("\\n"));
    }

    public static String[] cutArrayMoreThan15Line(String[] strArray) {
        return Arrays.copyOfRange(strArray, 0, 15);
    }

    public static Attributes stacktraceAttrCutMoreThan15Line(Attributes attr) {
        if (Objects.nonNull(attr) && hasStacktraceException(attr)) {
            String[] splitByNewLine = getStacktraceExceptionSplitByLine(attr);
            if (splitByNewLine.length > 15) {
                return Attributes.builder()
                        .putAll(attr)
                        .remove(AttributeKey.stringKey(EXCEPTION_STACKTRACE_ATTR))
                        .put(AttributeKey.stringKey(EXCEPTION_STACKTRACE_ATTR), collectArrayToString(splitByNewLine))
                        .build();
            }
        }
        return attr;
    }
}
