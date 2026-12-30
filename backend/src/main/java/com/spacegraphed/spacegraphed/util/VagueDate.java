package com.spacegraphed.spacegraphed.util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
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

    private final int decade;
    private final int year;
    private final int quarter;
    private final int month;
    private final int day;
    private final int hour;
    private final int minute;
    private final int second;

    /**
     * A flag indicating whether the time interval should be extended one unit in either direction
     */
    private final boolean isUncertain;

    /**
     * A flag indicating that the end of an event has not yet occurred.
     */
    private final boolean isCurrent;

    /**
     * The most precise time measurement of the vague date
     */
    private final Precision precision;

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

    private VagueDate(int decade, int year, int quarter, int month, int day, int hour, int minute, int second, boolean isUncertain, boolean isCurrent, Precision precision) {
        this.decade = decade;
        this.year = year;
        this.quarter = quarter;
        this.month = month;
        this.day = day;
        this.hour = hour;
        this.minute = minute;
        this.second = second;
        this.isUncertain = isUncertain;
        this.isCurrent = isCurrent;
        this.precision = precision;
    }

    private VagueDate() {
        this.decade = -1;
        this.year = -1;
        this.quarter = -1;
        this.month = -1;
        this.day = -1;
        this.hour = -1;
        this.minute = -1;
        this.second = -1;
        this.isUncertain = false;
        this.isCurrent = false;
        this.precision = Precision.NONE;
    }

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

        int decade = -1;
        int year = -1;
        int quarter = -1;
        int month = -1;
        int day = -1;
        int hour = -1;
        int minute = -1;
        int second = -1;
        boolean isUncertain = false;
        boolean isCurrent = false;
        Precision precision;

        if (text.equals("-") || text.equals("?")) {
            return new VagueDate();
        } else if (text.contains("?")) {
            text = text.replace("?", "");
            isUncertain = true;
        } else if (text.contains("*")) {
            text = text.replace("*", "");
            isCurrent = true;
        }
        List<String> segments = Arrays.asList(text.split("\\s+|:|\\."));

        if (segments.get(0).contains("s")) {
            decade = Integer.parseInt(text.split("s")[0]);
            precision = Precision.DECADE;
        } else {
            year = Integer.parseInt(segments.get(0));
            precision = Precision.YEAR;
        }

        if (segments.size() < 2) return new VagueDate(decade, year, quarter, month, day, hour, minute, second, isUncertain, isCurrent, precision);
        if (segments.get(1).contains("Q")) {
            quarter = Integer.parseInt(segments.get(1).substring(1));
            precision = Precision.QUARTER;
        } else {
            month = MONTH_TO_NUMBER.get(segments.get(1));
            precision = Precision.MONTH;
        }

        if (segments.size() < 3) return new VagueDate(decade, year, quarter, month, day, hour, minute, second, isUncertain, isCurrent, precision);
        day = Integer.parseInt(segments.get(2));
        precision = Precision.DAY;

        if (segments.size() < 4) return new VagueDate(decade, year, quarter, month, day, hour, minute, second, isUncertain, isCurrent, precision);
        hour = Integer.parseInt(segments.get(3).substring(0, 2));
        minute = Integer.parseInt(segments.get(3).substring(2, 4));
        precision = Precision.MINUTE;

        if (segments.size() < 5) return new VagueDate(decade, year, quarter, month, day, hour, minute, second, isUncertain, isCurrent, precision);
        second = Integer.parseInt(segments.get(4));
        precision = Precision.SECOND;
        return new VagueDate(decade, year, quarter, month, day, hour, minute, second, isUncertain, isCurrent, precision);
    }

    /**
     * @return the earliest possible instant within the vague date uncertainty interval
     */
    public Instant getBeginning() {
        ZonedDateTime baseDateTime = this.toZonedDateTime();
        if (this.isCurrent) return baseDateTime.toInstant();
        if (!this.isUncertain) return baseDateTime.toInstant();

        return switch (this.precision) {
            case DECADE -> baseDateTime.minusYears(10).toInstant();
            case YEAR -> baseDateTime.minusYears(1).toInstant();
            case QUARTER -> baseDateTime.minusMonths(3).toInstant();
            case MONTH -> baseDateTime.minusMonths(1).toInstant();
            case DAY -> baseDateTime.minusDays(1).toInstant();
            case MINUTE -> baseDateTime.minusMinutes(1).toInstant();
            case SECOND -> baseDateTime.minusSeconds(1).toInstant();
            case NONE -> LocalDateTime.MIN.atZone(ZoneOffset.UTC).toInstant();
        };
    }

    /**
     * @return the approximate midpoint of the vague date uncertainty interval
     */
    public Instant getMidpoint() {
        ZonedDateTime baseDateTime = this.toZonedDateTime();
        if (this.isCurrent) return baseDateTime.toInstant();

        return switch (this.precision) {
            case DECADE -> baseDateTime.plusYears(5).toInstant();
            case YEAR -> baseDateTime.plusMonths(6).toInstant();
            case QUARTER -> baseDateTime.plusDays(45).toInstant();
            case MONTH -> baseDateTime.plusDays(15).toInstant();
            case DAY -> baseDateTime.plusHours(12).toInstant();
            case MINUTE -> baseDateTime.plusSeconds(30).toInstant();
            case SECOND -> baseDateTime.toInstant();
            case NONE -> LocalDateTime.MIN.atZone(ZoneOffset.UTC).toInstant();
        };
    }

    /**
     * @return the latest possible instant within the vague date uncertainty interval
     */
    public Instant getEnd() {
        ZonedDateTime baseDateTime = this.toZonedDateTime();
        if (this.isCurrent) return baseDateTime.toInstant();
        int multiplier = this.isUncertain ? 2 : 1;

        return switch (this.precision) {
            case DECADE -> baseDateTime.plusYears(10 * multiplier).toInstant();
            case YEAR -> baseDateTime.plusYears(multiplier).toInstant();
            case QUARTER -> baseDateTime.plusMonths(3 * multiplier).toInstant();
            case MONTH -> baseDateTime.plusMonths(multiplier).toInstant();
            case DAY -> baseDateTime.plusDays(multiplier).toInstant();
            case MINUTE -> baseDateTime.minusMinutes(multiplier).toInstant();
            case SECOND -> baseDateTime.plusSeconds(multiplier).toInstant();
            case NONE -> LocalDateTime.MAX.atZone(ZoneOffset.UTC).toInstant();
        };
    }

    /**
     * @return the current date and time in UTC from the system clock
     */
    public static VagueDate now() {
        ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC);
        int year = now.getYear();
        int month = now.getMonthValue();
        int day = now.getDayOfMonth();
        int hour = now.getHour();
        int minute = now.getMinute();
        int second = now.getSecond();
        return new VagueDate(-1, year, -1, month, day, hour, minute, second, false, true, Precision.SECOND);
    }

    /**
     * @return a {@link ZonedDateTime} based on the beginning of vague date, ignoring the uncertainty flag.
     * The zone is UTC
     */
    public ZonedDateTime toZonedDateTime() {
        LocalDateTime dateTime;
        if (this.isCurrent) {
            dateTime = LocalDateTime.now();
        } else if (this.precision.equals(Precision.SECOND)) {
            dateTime = LocalDateTime.of(this.year, this.month, this.day, this.hour, this.minute, this.second);
        } else if (this.precision.equals(Precision.MINUTE)) {
            dateTime = LocalDateTime.of(this.year, this.month, this.day, this.hour, this.minute);
        } else if (this.precision.equals(Precision.DAY)) {
            dateTime = LocalDateTime.of(this.year, this.month, this.day, 0, 0);
        } else if (this.precision.equals(Precision.MONTH)) {
            dateTime = LocalDateTime.of(this.year, this.month, 1, 0, 0);
        } else if (this.precision.equals(Precision.QUARTER)) {
            dateTime = LocalDateTime.of(this.year, this.quarter * 3 - 2, 1, 0, 0);
        } else if (this.precision.equals(Precision.YEAR)) {
            dateTime = LocalDateTime.of(this.year, 1, 1, 0, 0);
        } else if (this.precision.equals(Precision.DECADE)) {
            dateTime = LocalDateTime.of(this.decade, 1, 1, 0, 0);
        } else {
            dateTime = LocalDateTime.of(0, 1, 1, 0, 0);
        }
        return dateTime.atZone(ZoneOffset.UTC);
    }

    /**
     * @return a {@link Instant} based on the beginning of vague date, ignoring the uncertainty flag
     */
    public Instant toInstant() {
        return this.toZonedDateTime().toInstant();
    }

    /**
     * Returns true if the date has no precision
     * @return true if the {@code vagueDate} is null
     */
    public boolean isNull() {
        return this.precision.equals(Precision.NONE);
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
        return this.toInstant().isBefore(otherVagueDate.toInstant());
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
        return this.toInstant().compareTo(otherVagueDate.toInstant());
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
        if (this.precision.equals(Precision.NONE)) return "?";
        if (this.precision.equals(Precision.DECADE)) return this.decade + "s" + (this.isUncertain ? "?" : "");

        StringBuilder builder = buildVagueDateString();
        if (this.isCurrent) builder.append("*");
        else if (this.isUncertain) builder.append("?");
        return builder.toString();
    }

    /**
     * @return a vague date string without flags
     */
    private StringBuilder buildVagueDateString() {
        StringBuilder builder = new StringBuilder();

        builder.append(String.format("%04d", this.year));
        if (this.precision.equals(Precision.QUARTER)) builder.append(" Q").append(this.quarter);

        builder.append(" ").append(NUMBER_TO_MONTH.get(this.month));
        if (this.precision.equals(Precision.MONTH)) return builder;

        builder.append(this.day < 10 ? "  " : " ").append(this.day);
        if (this.precision.equals(Precision.DAY)) return builder;

        builder.append(" ").append(String.format("%02d", this.hour)).append(String.format("%02d", this.minute));
        if (this.precision.equals(Precision.MINUTE)) return builder;

        builder.append(":").append(String.format("%02d", this.second));
        return builder;
    }
}
