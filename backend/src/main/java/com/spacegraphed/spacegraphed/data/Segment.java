package com.spacegraphed.spacegraphed.data;

import com.spacegraphed.spacegraphed.util.VagueDate;

import java.util.List;

public class Segment implements Comparable<Segment> {

    public final String rideRoleCode;
    public final int segmentNumber;
    public final String segRoleCode;
    public final String beginSegment;
    public final String endSegment;
    public final VagueDate beginningDate;
    public final VagueDate endDate;

    public Ride ride;

    public Segment(List<String> fields) {
        rideRoleCode = fields.get(0);
        segmentNumber = Integer.parseInt(fields.get(1));
        segRoleCode = fields.get(2);
        beginSegment = fields.get(7);
        endSegment = fields.get(9);
        beginningDate = VagueDate.parse(fields.get(6));
        endDate = VagueDate.parse(fields.get(8));
    }

    public boolean isDocking() {
        return endSegment.startsWith("Docked with") || endSegment.startsWith("Redocked with");
    }

    public boolean isUndocking() {
        return endSegment.startsWith("Transfer to");
    }

    public boolean dockedWith(String domain) {
        return endSegment.matches("^Docked with " + domain);
    }

    public boolean isLanding() {
        return endSegment.matches("^Land(ed)? on .+");
    }

    public String toString() {
        return beginSegment + " - " + endSegment;
    }

    @Override
    public int compareTo(Segment otherSegment) {
        return beginningDate.compareTo(otherSegment.beginningDate);
    }
}
