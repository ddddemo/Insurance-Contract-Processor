package uz.uzum.insurance.helper;

import io.sentry.Sentry;
import jakarta.servlet.http.HttpServletRequest;
import lombok.experimental.UtilityClass;
import org.springframework.lang.Nullable;

/**
 * Utility class for capturing exceptions and sending them to Sentry.
 *
 * @author Doston Bokhodirov
 * @since 16.02.2024
 */
@UtilityClass
public class SentryUtils {

    /**
     * Captures the given exception and sends it to Sentry.
     *
     * @param e The exception to be captured.
     */
    public static void captureException(final Exception e) {
        captureException(e, null);
    }

    /**
     * Captures the given throwable and sends it to Sentry.
     *
     * @param throwable The throwable to be captured.
     */
    public static void captureException(final Throwable throwable) {
        captureException(throwable, null);
    }

    /**
     * Captures the given exception and sends it to Sentry along with additional request information.
     *
     * @param e       The exception to be captured.
     * @param request The HttpServletRequest containing additional request information (can be null).
     */
    public static void captureException(final Exception e, @Nullable HttpServletRequest request) {
        Sentry.setTag("Unhandled", "true");
        Sentry.captureException(e);
    }

    /**
     * Captures the given throwable and sends it to Sentry along with additional request information.
     *
     * @param throwable The throwable to be captured.
     * @param request   The HttpServletRequest containing additional request information (can be null).
     */
    public static void captureException(final Throwable throwable, @Nullable HttpServletRequest request) {
        Sentry.setTag("Unhandled", "true");
        Sentry.captureException(throwable);
    }

}
