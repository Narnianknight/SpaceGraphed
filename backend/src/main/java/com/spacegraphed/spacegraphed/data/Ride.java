package com.spacegraphed.spacegraphed.data;

import com.fasterxml.jackson.annotation.JsonCreator;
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
    public final String astronautId;
    public final VagueDate beginningDate;
    public final Duration duration;

    public Astronaut astronaut;
    public Mission mission;
    public Role role;
    public List<Segment> segments = new ArrayList<>();

    public static class Role {

        public String translation;
        public String unirole;

        @JsonCreator
        public Role() {}

        public Role(com.spacegraphed.spacegraphed.data.Role role) {
            this.translation = role.translation;
            this.unirole = role.unirole;
        }

        public Role(String roleTagNumber, com.spacegraphed.spacegraphed.data.Role role) {
            this.translation = role.translation + " " + roleTagNumber;
            this.unirole = role.unirole + " " + roleTagNumber;
        }

        @Override
        public String toString() {
            return this.translation;
        }
    }

    /**
     * Constructs a ride object with data from the "Human Space Rides" list
     * @param fields A list of elements from one ride row
     */
    public Ride(List<String> fields) {
        this.roleCode = fields.get(3);
        this.hsfId = fields.get(5);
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

    /**
     * Gets the role tag similar to {@link #getRoleTag}, but without the number
     * <p>
     * For example, a roleCode {@code ART2/MS1} will return {@code MS}
     *
     * @return the ride's base role tag
     */
    public String getBaseRoleTag() {
        return this.getRoleTag().replaceAll("\\d", "");
    }

    /**
     * Gets the role tag similar to {@link #getRoleTag}, but only the number
     * <p>
     * For example, a roleCode {@code ART2/MS1} will return {@code 1}
     *
     * @return the ride's role tag number
     */
    public String getRoleTagNumber() {
        return this.getRoleTag().replaceAll("\\D", "");
    }

    /**
     * Gets the role tag portion of the {@link #roleCode} (the part after the "/"), corresponding to {@link com.spacegraphed.spacegraphed.data.Role Role}'s {@link com.spacegraphed.spacegraphed.data.Role#tag tag}
     * <p>
     * For example, a roleCode {@code A11/CDR} will return {@code CDR}
     *
     * @return the ride's role tag
     */
    public String getRoleTag() {
        return this.roleCode.split("/")[1];
    }

    /**
     * @return true if the role tag contains a number (e.g. MS1), otherwise false
     */
    public boolean roleTagHasNumber() {
        return this.getRoleTag().matches(".*\\d");
    }

    @Override
    public String toString() {
        return this.astronaut == null ? this.roleCode : this.mission.name + " - " + this.astronaut.name;
    }
}
