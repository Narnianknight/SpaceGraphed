package com.spacegraphed.spacegraphed.data;

import com.spacegraphed.spacegraphed.util.Utilities;
import com.spacegraphed.spacegraphed.util.VagueDate;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Explanation at <a href="https://planet4589.org/space/astro/web/ridecols.html">List of spaceflight rides</a>
 */
public class Ride {

    public final String roleCode;
    public final String hsfId;
    public final String role;
    public final String astronautId;
    public final VagueDate beginningDate;
    public final Duration duration;

    public Astronaut astronaut;
    public Mission mission;
    public List<Segment> segments = new ArrayList<>();

    /**
     * Constructs a ride object with data from the "Human Space Rides" list
     * @param fields A list of elements from one ride row
     */
    public Ride(List<String> fields) {
        this.roleCode = fields.get(3);
        this.hsfId = fields.get(5);
        this.role = fields.get(6);
        this.astronautId = fields.get(11);
        this.beginningDate = VagueDate.parse(fields.get(12));
        this.duration = Utilities.parseDuration(fields.get(13));
    }

    /**
     * Gets the hsfTag portion of the {@link #roleCode} (the part before the "/"), corresponding to {@link Mission}'s {@link Mission#hsfTag hsfTag}
     * <p>
     * For example, a roleCode {@code A11/CDR} will return {@code A11}
     *
     * @return the ride's mission's hsfTag
     */
    public String getHsfTag() {
        return this.roleCode.split("/")[0];
    }

    @Override
    public String toString() {
        return this.mission.name + " - " + this.astronaut.name;
    }
}
