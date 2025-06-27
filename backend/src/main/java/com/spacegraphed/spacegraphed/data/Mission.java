package com.spacegraphed.spacegraphed.data;

import com.spacegraphed.spacegraphed.util.VagueDate;

import java.util.ArrayList;
import java.util.List;

public class Mission {

    public final String hsfId;
    public final String name;
    public final VagueDate beginningDate;
    public final VagueDate endDate;
    public final String program;
    public final String type;

    public ArrayList<Ride> rides = new ArrayList<>();

    public Mission(List<String> fields) {
        this.hsfId = fields.get(0);
        this.name = fields.get(4);
        this.beginningDate = VagueDate.parse(fields.get(5));
        this.endDate = VagueDate.parse(fields.get(6));
        this.program = fields.get(11);
        this.type = fields.get(16);
    }

    public String toString() {
        return this.name;
    }
}
