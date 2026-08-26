package com.spacegraphed.spacegraphed.util;

import org.springframework.lang.Nullable;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * A date with varying possible levels of precision, as described at
 * <a href="https://planet4589.org/space/gcat/web/intro/vague.html">Time Representations and Vague Date Format</a>.
 * The precision is the most specific of the following:<br />
 * <ul>
 *     <li>decade</li>
 *     <li>year</li>
 *     <li>quarter</li>
 *     <li>month</li>
 *     <li>day</li>
 *     <li>hour</li>
 *     <li>minute</li>
 *     <li>second</li>
 * </ul>
 * An event described by a vague date may fall any time within the duration of the most specific field.
 * A question mark indicates that the possible times are extended in one interval in either direction
 * <p>
 * A question mark indicates the date describing an event is not the end date of that event,
 * but rather the event is ongoing.
 */
public class VagueDate implements Comparable<VagueDate> {

    enum Precision {
        NONE,
        DECADE,
        YEAR,
        QUARTER,
        MONTH,
        DAY,
        MINUTE,
        SECOND
    }

    @Nullable private Integer decade;
    @Nullable private Integer year;
    @Nullable private Integer quarter;
    @Nullable private Integer month;
    @Nullable private Integer day;
    @Nullable private Integer hour;
    @Nullable private Integer minute;
    @Nullable private Integer second;

    /**
     * A flag indicating whether the time interval should be extended one unit in either direction
     */
    private boolean isUncertain = false;

    /**
     * A flag indicating that the end of an event has not yet occurred.
     */
    private boolean isCurrent = false;

    /**
     * The most precise time measurement of the vague date
     */
    private Precision precision;

    private static final Map<String, Integer> MONTH_TO_NUMBER = Map.ofEntries(
            Map.entry("Jan", 1),
            Map.entry("Feb", 2),
            Map.entry("Mar", 3),
            Map.entry("Apr", 4),
            Map.entry("May", 5),
            Map.entry("Jun", 6),
            Map.entry("Jul", 7),
            Map.entry("Aug", 8),
            Map.entry("Sep", 9),
            Map.entry("Oct", 10),
            Map.entry("Nov", 11),
            Map.entry("Dec", 12)
    );

    private static final Map<Integer, String> NUMBER_TO_MONTH = Map.ofEntries(
            Map.entry( 1,"Jan"),
            Map.entry( 2,"Feb"),
            Map.entry( 3,"Mar"),
            Map.entry( 4,"Apr"),
            Map.entry( 5,"May"),
            Map.entry( 6,"Jun"),
            Map.entry( 7,"Jul"),
            Map.entry( 8,"Aug"),
            Map.entry( 9,"Sep"),
            Map.entry( 10,"Oct"),
            Map.entry( 11,"Nov"),
            Map.entry( 12,"Dec")
    );

    /**
     * Private constructor. There is no need to create vague dates without the parser.
     */
    private VagueDate() {}

    /**
     * Obtains a vague date from a string in the vague date format
     * @param text The vague date
     * @return a {@code Duration}
     */
    public static VagueDate parse(String text) {
        // Handle typo in astro.html (AS-00618)
        if (text.equals("1950 Jan 7")) {
            text = "1950 Jan  7";
        }

        if (!text.matches("-|\\?|^\\d{1,4}([MCs]|\\s(Q1|Q2|Q3|Q4|Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)((\\s\\d{2}|\\s{2}\\d)(\\.\\d{1,2}|(\\s(\\d{1,2}h|\\d{4}((:\\d{2})(\\.\\d{1,3})?)?)))?)?)?[*?]?$")) {
            throw new DateTimeParseException(String.format("'%s' is not a valid vague date", text), text, 0);
        }
        VagueDate vagueDate = new VagueDate();
        if (text.equals("-") || text.equals("?")) {
            return vagueDate;
        } else if (text.contains("?")) {
            text = text.replace("?", "");
            vagueDate.isUncertain = true;
        } else if (text.contains("*")) {
            text = text.replace("*", "");
            vagueDate.isCurrent = true;
        }
        List<String> segments = Arrays.asList(text.split("\\s+|:|\\."));

        if (segments.get(0).contains("s")) {
            vagueDate.decade = Integer.valueOf(text.split("s")[0]);
            vagueDate.precision = Precision.DECADE;
        } else {
            vagueDate.year = Integer.valueOf(segments.get(0));
            vagueDate.precision = Precision.YEAR;
        }

        if (segments.size() < 2) return vagueDate;
        if (segments.get(1).contains("Q")) {
            vagueDate.quarter = Integer.valueOf(segments.get(1).substring(1));
            vagueDate.precision = Precision.QUARTER;
        } else {
            vagueDate.month = MONTH_TO_NUMBER.get(segments.get(1));
            vagueDate.precision = Precision.MONTH;
        }

        if (segments.size() < 3) return vagueDate;
        vagueDate.day = Integer.valueOf(segments.get(2));
        vagueDate.precision = Precision.DAY;

        if (segments.size() < 4) return vagueDate;
        vagueDate.hour = Integer.valueOf(segments.get(3).substring(0, 2));
        vagueDate.minute = Integer.valueOf(segments.get(3).substring(2, 4));
        vagueDate.precision = Precision.MINUTE;

        if (segments.size() < 5) return vagueDate;
        vagueDate.second = Integer.valueOf(segments.get(4));
        vagueDate.precision = Precision.SECOND;
        return vagueDate;
    }

    /**
     * @return the earliest possible date and time within the vague date uncertainty interval
     */
    public LocalDateTime getBeginning() {
        LocalDateTime baseDateTime = toLocalDateTime();
        if (this.isCurrent) return baseDateTime;
        if (!this.isUncertain) return baseDateTime;

        return switch (this.precision) {
            case DECADE -> baseDateTime.minusYears(10);
            case YEAR -> baseDateTime.minusYears(1);
            case QUARTER -> baseDateTime.minusMonths(3);
            case MONTH -> baseDateTime.minusMonths(1);
            case DAY -> baseDateTime.minusDays(1);
            case MINUTE -> baseDateTime.minusMinutes(1);
            case SECOND -> baseDateTime.minusSeconds(1);
            case NONE -> LocalDateTime.MIN;
        };
    }

    /**
     * @return the approximate midpoint of the vague date uncertainty interval
     */
    public LocalDateTime getMidpoint() {
        LocalDateTime baseDateTime = toLocalDateTime();
        if (this.isCurrent) return baseDateTime;

        return switch (this.precision) {
            case DECADE -> baseDateTime.plusYears(5);
            case YEAR -> baseDateTime.plusMonths(6);
            case QUARTER -> baseDateTime.plusDays(45);
            case MONTH -> baseDateTime.plusDays(15);
            case DAY -> baseDateTime.plusHours(12);
            case MINUTE -> baseDateTime.plusSeconds(30);
            case SECOND -> baseDateTime;
            case NONE -> LocalDateTime.MIN;
        };
    }

    /**
     * @return the latest possible date and time within the vague date uncertainty interval
     */
    public LocalDateTime getEnd() {
        LocalDateTime baseDateTime = toLocalDateTime();
        if (this.isCurrent) return baseDateTime;
        int multiplier = this.isUncertain ? 2 : 1;

        return switch (this.precision) {
            case DECADE -> baseDateTime.plusYears(10 * multiplier);
            case YEAR -> baseDateTime.plusYears(multiplier);
            case QUARTER -> baseDateTime.plusMonths(3 * multiplier);
            case MONTH -> baseDateTime.plusMonths(multiplier);
            case DAY -> baseDateTime.plusDays(multiplier);
            case MINUTE -> baseDateTime.minusMinutes(multiplier);
            case SECOND -> baseDateTime.plusSeconds(multiplier);
            case NONE -> LocalDateTime.MAX;
        };
    }

    /**
     * @return the current date and time in UTC from the system clock
     */
    public static VagueDate now() {
        VagueDate now = new VagueDate();
        LocalDateTime nowUTC = LocalDateTime.now(Clock.systemUTC().getZone());
        now.year = nowUTC.getYear();
        now.month = nowUTC.getMonthValue();
        now.day = nowUTC.getDayOfMonth();
        now.hour = nowUTC.getHour();
        now.minute = nowUTC.getMinute();
        now.second = nowUTC.getSecond();
        now.precision = Precision.SECOND;
        now.isCurrent = true;
        return now;
    }

    /**
     * @return a {@link LocalDateTime} based on the beginning of vague date, ignoring the uncertainty flag
     */
    public LocalDateTime toLocalDateTime() {
        if (this.isCurrent) {
            return LocalDateTime.now();
        } else if (this.decade != null) {
            return LocalDateTime.of(this.decade, 1, 1, 0, 0);
        } else if (this.quarter != null) {
            return LocalDateTime.of(this.year, this.quarter * 3 - 2, 1, 0, 0);
        } else if (this.second != null) {
            return LocalDateTime.of(this.year, this.month, this.day, this.hour, this.minute, this.second);
        } else if (this.minute != null) {
            return LocalDateTime.of(this.year, this.month, this.day, this.hour, this.minute);
        } else if (this.hour != null) {
            return LocalDateTime.of(this.year, this.month, this.day, this.hour, 0);
        } else if (this.day != null) {
            return LocalDateTime.of(this.year, this.month, this.day, 0, 0);
        } else if (this.month != null) {
            return LocalDateTime.of(this.year, this.month, 1, 0, 0);
        } else if (this.year != null) {
            return LocalDateTime.of(this.year, 1, 1, 0, 0);
        } else {
            return LocalDateTime.of(0, 1, 1, 0, 0);
        }
    }

    /**
     * Returns true if all the time fields are null
     * @return true if the {@code vagueDate} is null
     */
    public boolean isNull() {
        return this.decade == null &&
                this.year == null &&
                this.quarter == null &&
                this.month == null &&
                this.day == null &&
                this.hour == null &&
                this.minute == null &&
                this.second == null;
    }

    /**
     * Checks if this vague date is before the specified vague date.
     * <p>
     * This checks to see if this vague date represents a point on the
     * time-line before the other vague date.
     * <pre>
     *   VagueDate a = VagueDate.parse("2012 Jun 30 1200");
     *   VagueDate b = VagueDate.parse("2012 Jul 01 1200");
     *   a.isBefore(b) == true
     *   a.isBefore(a) == false
     *   b.isBefore(a) == false
     * </pre>
     * <p>
     * This method only considers the position of the two vague dates on the time-line.
     * It does not take into account uncertainty, currency, or precision.
     *
     * @param otherVagueDate  the other vague date to compare to
     * @return true if this vague date is before the specified vague date
     */
    public boolean isBefore(VagueDate otherVagueDate) {
        return this.toLocalDateTime().isBefore(otherVagueDate.toLocalDateTime());
    }

    /**
     * @return true if the event the vague date is referring to is still ongoing
     */
    public boolean isCurrent() {
        return this.isCurrent;
    }

    /**
     * Compares this vague date to another vague date.
     * <p>
     * The comparison is primarily based on the vague date, from earliest to latest.
     * It is "consistent with equals", as defined by {@link Comparable}.
     * <p>
     * This method only considers the position of the two vague dates on the time-line.
     * It does not take into account uncertainty, currency, or precision.
     *
     * @param otherVagueDate the other vague date to compare to
     */
    @Override
    public int compareTo(VagueDate otherVagueDate) {
        return this.toLocalDateTime().compareTo(otherVagueDate.toLocalDateTime());
    }

    /**
     * Checks if this vague date is equal to the specified vague date.
     * <p>
     * This method considers not only all time values, but also uncertainty, currency, and precision.
     *
     * @param o the other vague date to compare to, not null
     * @return true if this vague date is equal to the specified vague date
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || this.getClass() != o.getClass()) return false;
        VagueDate vagueDate = (VagueDate) o;
        return Objects.equals(this.decade, vagueDate.decade) &&
                Objects.equals(this.year, vagueDate.year) &&
                Objects.equals(this.quarter, vagueDate.quarter) &&
                Objects.equals(this.month, vagueDate.month) &&
                Objects.equals(this.day, vagueDate.day) &&
                Objects.equals(this.hour, vagueDate.hour) &&
                Objects.equals(this.minute, vagueDate.minute) &&
                Objects.equals(this.second, vagueDate.second) &&
                this.isUncertain == vagueDate.isUncertain &&
                this.isCurrent == vagueDate.isCurrent &&
                this.precision == vagueDate.precision;
    }

    /**
     * A hash code for this vague date.
     *
     * @return a suitable hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(this.decade,
                this.year,
                this.quarter,
                this.month,
                this.day,
                this.hour,
                this.minute,
                this.second,
                this.isUncertain,
                this.isCurrent,
                this.precision);
    }

    /**
     * Converts a vague date to a string.
     * The result is in the same format as the one used by GCAT, that is
     * {@code YYYY MMM (D)D hhmm:ss(?)(*)}, {@code YYYY QQ(?)}, or {@code YYYYs(?)}
     * (items in parentheses optional). Only elements up to the most specific are included.
     * @return a vague date string
     */
    @Override
    public String toString() {
        if (this.decade != null) return this.decade + "s" + (this.isUncertain ? "?" : "");

        StringBuilder builder = new StringBuilder();
        if (this.year != null) builder.append(String.format("%04d", this.year));
        if (this.quarter != null) builder.append(" Q").append(this.quarter);
        if (this.month != null) builder.append(" ").append(NUMBER_TO_MONTH.get(this.month));
        if (this.day != null) builder.append(this.day < 10 ? "  " : " ").append(this.day);
        if (this.hour != null) builder.append(" ").append(String.format("%02d", this.hour)).append(String.format("%02d", this.minute));
        if (this.second != null) builder.append(":").append(String.format("%02d", this.second));
        if (this.isCurrent) builder.append("*");
        else if (this.isUncertain) builder.append("?");
        return builder.toString();
    }
}
