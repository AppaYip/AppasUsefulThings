package io.github.AppaYip.appasUsefulThings.cooldownManager;

import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Objects;

@SuppressWarnings("unused")
public final class TimeFormatter {

    private TimeFormatter() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Holds the singular and plural display strings for hours, minutes, and seconds.
     *
     * @param hourSingular      label for exactly 1 hour
     * @param hourPlural        label for any other count
     * @param minuteSingular    label for exactly 1 minute
     * @param minutePlural      label for any other count
     * @param secondSingular    label for exactly 1 second
     * @param secondPlural      label for any other count
     */
    public record Labels(
        String hourSingular, String hourPlural,
        String minuteSingular, String minutePlural,
        String secondSingular, String secondPlural
    ) {
        public Labels {
            Objects.requireNonNull(hourSingular);
            Objects.requireNonNull(hourPlural);
            Objects.requireNonNull(minuteSingular);
            Objects.requireNonNull(minutePlural);
            Objects.requireNonNull(secondSingular);
            Objects.requireNonNull(secondPlural);
        }
    }

    /**
     * Built-in formatting presets
     */
    public enum Format {
        LONG(new Labels(" hour", " hours", " minute", " minutes", " second", " seconds"), ", "),
        SHORT(new Labels("h", "h", "m", "m", "s", "s"), " ");

        private final Labels labels;
        private final String separator;

        Format(Labels labels, String separator) {
            this.labels = labels;
            this.separator = separator;
        }
    }


    /**
     * Formats milliseconds using a format.
     *
     * @param millis the duration in milliseconds
     * @param format The format to use. See {@link Format}
     * @return pretty string, {@code "2 minutes, 6 seconds"}.
     */
    public static @NotNull String format(long millis, @NotNull final Format format) {
        Objects.requireNonNull(format);
        return format(Duration.ofMillis(millis), format);
    }

    /**
     * Formats a duration using a format.
     *
     * @param duration The duration to format.
     * @param format The format to use. See {@link Format}
     * @return pretty string, "2 minutes, 6 seconds".
     */
    public static @NotNull String format(@NotNull final Duration duration, @NotNull final Format format) {
        Objects.requireNonNull(format);
        Objects.requireNonNull(duration);

        return format(duration, format.labels, format.separator);
    }


    /**
     * Formats duration using a Label and a separator string.
     *
     * <p>Negative durations are treated as zero. If the duration
     * contains no complete hours, minutes, or seconds, the result
     * will display zero seconds.</p>
     *
     * @param duration The duration to format.
     * @param labels The Label to use for unit strings
     * @param separator The string placed in between each unit.
     * @return Pretty string, {@code "2 minutes, 6 seconds"}.
     */
    public static @NotNull String format(@NotNull final Duration duration, @NotNull final Labels labels, @NotNull final String separator) {
        Objects.requireNonNull(duration);
        Objects.requireNonNull(labels);
        Objects.requireNonNull(separator);

        Duration d = duration.isNegative()
                ? Duration.ZERO
                : duration;

        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();
        long seconds = duration.toSecondsPart();

        StringBuilder sb = new StringBuilder();

        appendUnit(sb, hours, labels.hourSingular(), labels.hourPlural(), separator);
        appendUnit(sb, minutes, labels.minuteSingular(), labels.minutePlural(), separator);

        if (seconds > 0 || sb.isEmpty()) {
            if (!sb.isEmpty()) sb.append(separator);
            sb.append(seconds).append(seconds == 1
                    ? labels.secondSingular()
                    : labels.secondPlural()
            );
        }

        return sb.toString();
    }

    /**
     * Appends singular time unit to builder if value is greater than zero.
     *
     * @param sb The string builder
     * @param value The value of the unit
     * @param singular The label to use when value == 1
     * @param plural The label to use when value != 1
     * @param separator The separator between appends if builder is non-empty
     */
    private static void appendUnit(StringBuilder sb, long value, String singular, String plural, String separator) {
        if (value > 0) {
            if (!sb.isEmpty()) {sb.append(separator);}
            sb.append(value).append(value == 1 ? singular : plural);
        }
    }
}
