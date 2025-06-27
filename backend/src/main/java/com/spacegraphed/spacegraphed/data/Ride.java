package com.spacegraphed.spacegraphed.data;

import com.spacegraphed.spacegraphed.util.Utilities;
import com.spacegraphed.spacegraphed.util.VagueDate;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class Ride {

    public final String rideRoleCode;
    public final String hsfId;
    public final String role;
    public final String astronautId;
    public final VagueDate beginningDate;
    public final Duration duration;

    public Astronaut astronaut;
    public Mission mission;
    public ArrayList<Segment> segments = new ArrayList<>();

    public Ride(List<String> fields) {
        this.rideRoleCode = fields.get(3);
        this.hsfId = fields.get(5);
        this.role = fields.get(6);
        this.astronautId = fields.get(11);
        this.beginningDate = VagueDate.parse(fields.get(12));
        this.duration = Utilities.parseDuration(fields.get(13));
    }

    public String toString() {
        return this.mission.name + " | " + this.astronaut.name;
    }
}
