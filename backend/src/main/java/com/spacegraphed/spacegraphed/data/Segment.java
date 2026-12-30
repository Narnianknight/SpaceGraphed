package com.spacegraphed.spacegraphed.data;

import com.spacegraphed.spacegraphed.util.VagueDate;

import java.util.List;

/**
 * Explanation at <a href="https://planet4589.org/space/astro/web/segcols.html">List of spaceflight segments</a>
 */
public class Segment implements Comparable<Segment> {

    public final String rideRoleCode;
    public final int segmentNumber;
    public final String segRoleCode;
    public final String beginSegment;
    public final String endSegment;
    public final VagueDate beginningDate;
    public final VagueDate endDate;

    public Ride ride;

    /**
     * Constructs a segment object with data from the "Ride Segments" list
     * @param fields A list of elements from one segment row
     */
    public Segment(List<String> fields) {
        this.rideRoleCode = fields.get(0);
        this.segmentNumber = Integer.parseInt(fields.get(1));
        this.segRoleCode = fields.get(2);
        this.beginSegment = fields.get(7);
        this.endSegment = fields.get(9);
        this.beginningDate = VagueDate.parse(fields.get(6));
        this.endDate = fields.get(8).equals("-") ? VagueDate.parse(fields.get(6) + "*") : VagueDate.parse(fields.get(8) // Ensure segments with no ending date are marked as current
                .replace("2009 Mar 17 2219:50", "2009 Mar 17 2119:50") // GCAT error
        );
    }

    /**
     * Gets the hsfTag portion of the {@link #segRoleCode} (the part before the "/"), corresponding to {@link Mission}'s {@link Mission#hsfTag hsfTag}
     * <p>
     * For example, a roleCode {@code A11/CDR} will return {@code A11}
     *
     * @return the segment's mission's hsfTag
     */
    public String getHsfTag() {
        return this.segRoleCode.split("/")[0];
    }

    /**
     * @return true if the beginning of the segment was a launch
     */
    public boolean isLaunch() {
        return this.beginSegment.matches("^Launch on .+");
    }

    /**
     * @return true if the end of the segment was a docking
     */
    public boolean isDocking() {
        return this.endSegment.matches("^Docked with .+");
    }

    /**
     * @return true if the astronaut in the segment is still in orbit
     */
    public boolean isInOrbit() {
        return this.endSegment.matches("In orbit");
    }

    /**
     * @return true if the end of the segment was a landing/splashdown
     */
    public boolean isLanding() {
        return this.endSegment.matches("^Land(ed)? on .+");
    }

    @Override
    public String toString() {
        return this.beginSegment + " - " + this.endSegment;
    }

    /**
     * Compares this segment to another segment.
     * <p>
     * The comparison is primarily based on the beginning date, from earliest to latest.
     * If the beginning dates are the same, the end dates are compared instead
     * It is "consistent with equals", as defined by {@link Comparable}.
     *
     * @param otherSegment the other segment to compare to
     */
    @Override
    public int compareTo(Segment otherSegment) {
        return this.beginningDate.compareTo(otherSegment.beginningDate) == 0 ? this.endDate.compareTo(otherSegment.endDate) : this.beginningDate.compareTo(otherSegment.beginningDate);
    }
}
