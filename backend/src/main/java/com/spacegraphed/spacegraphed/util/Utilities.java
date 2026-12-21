package com.spacegraphed.spacegraphed.util;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.time.Duration;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Utilities {

    /**
     * Creates an {@code InputStream} from a resource file
     * @param fileName the name of the file in the {@code resources} directory
     * @return an {@code InputStream} of the resource file
     */
    static InputStream getResourceInputStream(String fileName) {
        ClassLoader loader = Utilities.class.getClassLoader();
        return loader.getResourceAsStream(fileName);
    }

    /**
     * Returns a {@code T}, parsed from a JSON file
     *
     * @param pathName the path of the file in the {@code resources} directory
     * @param typeReference reference to class of {@code T}
     * @return a {@code T} matching the JSON file
     * @param <T> the type of the object the JSON represents
     */
    public static <T> T readJson(String pathName, TypeReference<T> typeReference) {
        return new ObjectMapper().readValue(getResourceInputStream(pathName), typeReference);
    }

    /**
     * Returns a match for a regular expression in a string
     * @param str The string to search
     * @param regex The regular expression
     * @return the first occurrence of the regular expression in the string if exists, otherwise an empty string
     */
    public static String match(String str, String regex) {
        Matcher matcher = Pattern.compile(regex).matcher(str);
        if (matcher.find()) return matcher.group();
        else return "";
    }

    /**
     * Converts a GCAT duration into a {@link Duration}
     * @param text GCAT duration, in the form {@code DD:hh:mm:ss}, {@code DD:hh:mm}, {@code hh:mm}, or {@code DD*} with an optional {@code *} or {@code ?}
     *            to signify an ongoing event, or imprecision, respectively
     * @return a corresponding {@link Duration}
     * @throws DateTimeParseException if the input duration is malformed
     */
    public static Duration parseDuration(String text) {
        text = text
                .replace("?", "")
                .replace("*", "").strip();

        Duration duration = null;
        if (text.matches("^\\d{1,4}(:\\d{2}:\\d{2}(:\\d{2})?)?[*?]?$")) {
            List<Integer> segments = Arrays.stream(text.split(":")).map(Integer::parseInt).toList();

            // Two-segment durations are in hours rather than days
            if (segments.size() == 2) return Duration.ofHours(segments.get(0)).plusMinutes(segments.get(1));

            duration = Duration.ofDays(segments.get(0));

            if (segments.size() < 2) return duration;
            duration = duration.plusHours(segments.get(1)).plusMinutes(segments.get(2));

            if (segments.size() < 4) return duration;
            duration = duration.plusSeconds(segments.get(3));
            return duration;
        } else {
            throw new DateTimeParseException(String.format("Text '%s' could not be parsed", text), text, 0);
        }
    }

    /**
     * Converts a {@link Duration} to a string with the format {@code DD:hh:mm:ss}
     * @param duration A {@code Duration}
     * @return a formatted string
     */
    public static String printDuration(Duration duration) {
        long days = duration.toDays();
        duration = duration.minusDays(days);
        long hours = duration.toHours();
        duration = duration.minusHours(hours);
        long minutes = duration.toMinutes();
        duration = duration.minusMinutes(minutes);
        long seconds = duration.toSeconds();

        return String.format("%s:%s:%s:%s", days, hours, minutes, seconds);
    }
}
