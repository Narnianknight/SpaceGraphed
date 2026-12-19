package com.spacegraphed.spacegraphed.data;

import com.spacegraphed.spacegraphed.util.VagueDate;

import java.util.ArrayList;
import java.util.List;

/**
 * Explanation at <a href="https://planet4589.org/space/astro/web/missions.html">List of spaceflight missions</a>
 */
public class Mission {

    public final String hsfId;
    public final String hsfTag;
    public final String designation;
    public final String name;
    public final VagueDate beginningDate;
    public final VagueDate endDate;
    public final String station;
    public final String program;
    public final String type;

    public List<Ride> rides = new ArrayList<>();

    /**
     * Constructs a mission object with data from the "Space Missions" list
     * @param fields A list of elements from one mission row
     */
    public Mission(List<String> fields) {
        this.hsfId = fields.get(0);
        this.hsfTag = fields.get(1);
        this.designation = fields.get(2);
        this.name = fields.get(4);
        this.beginningDate = VagueDate.parse(fields.get(5));
        this.endDate = VagueDate.parse(fields.get(6));
        this.station = fields.get(10);
        this.program = fields.get(11);
        this.type = fields.get(16);
    }

    @Override
    public String toString() {
        return this.name;
    }
}
