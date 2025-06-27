package com.spacegraphed.spacegraphed.data;

import com.spacegraphed.spacegraphed.util.VagueDate;

import java.util.List;

public class Segment {

    public final String rideRoleCode;
    public final int segmentNumber;
    public final String segRoleCode;
    public final String beginSegment;
    public final String endSegment;
    public final VagueDate beginningDate;
    public final VagueDate endDate;

    public Ride ride;

    public Segment(List<String> fields) {
        this.rideRoleCode = fields.get(0);
        this.segmentNumber = Integer.parseInt(fields.get(1));
        this.segRoleCode = fields.get(2);
        this.beginSegment = fields.get(7);
        this.endSegment = fields.get(9);
        this.beginningDate = VagueDate.parse(fields.get(6));
        this.endDate = VagueDate.parse(fields.get(8));
    }

    public String toString() {
        return this.beginSegment;
    }
}
