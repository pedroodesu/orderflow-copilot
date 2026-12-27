package io.github.pedroodesu.copilot.agent;

/** Turns a failure into a message for the person. */
final class Errors {

    private Errors() {
    }

    static String describe(Throwable failure) {
        String reason = "Error: " + failure.getMessage();
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (isRateLimit(cause)) {
                reason = "The model provider's rate limit was reached. Wait a minute and try again;"
                        + " if it keeps failing, the daily limit may be used up.";
                break;
            }
        }
        // A change may have run before the failure
        return reason + "\nIf you approved a change, check it in the ERP before asking again.";
    }

    private static boolean isRateLimit(Throwable cause) {
        return cause.getClass().getSimpleName().equals("RateLimitException")
                || (cause.getMessage() != null && cause.getMessage().startsWith("429"));
    }
}
