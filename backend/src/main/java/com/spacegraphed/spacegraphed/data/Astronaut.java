package com.spacegraphed.spacegraphed.data;

import com.spacegraphed.spacegraphed.util.Utilities;
import com.spacegraphed.spacegraphed.util.VagueDate;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Astronaut {

    public final String astronautId;
    public final String name;
    public final String commonName;
    public final String sex;
    public final VagueDate birthDate;
    public final VagueDate deathDate;
    public final String citizenship;
    public final String status;
    public final int numberOfFlights;
    public final int numberOfFlightsIncludingAborts;
    public final Duration duration;
    public final String flag;
    public final List<String> missions;

    public ArrayList<Ride> rides;

    /**
     * Constructs an astronaut object with data from the GCAT "Flown Astronauts" list
     * @param fields A list of elements from one astronaut row
     */
    public Astronaut(List<String> fields) {
        this.astronautId = fields.get(0);
        this.name = generateName(fields.get(1));
        this.commonName = generateCommonName(fields.get(1));
        this.sex = fields.get(11);
        this.birthDate = VagueDate.parse(fields.get(3));
        this.deathDate = VagueDate.parse(fields.get(4));
        this.citizenship = fields.get(5).equals("?") ? null : fields.get(5).replace("?", "");
        this.status = fields.get(7);
        this.numberOfFlights = Integer.parseInt(fields.get(8));
        this.numberOfFlightsIncludingAborts = Integer.parseInt(fields.get(9));
        this.duration = Utilities.parseDuration(fields.get(10));
        this.flag = fields.get(14);
        this.missions = Arrays.asList(fields.get(16).split(","));
    }

    /**
     * Returns the astronaut's full name, in its natural order, with any maiden names or nicknames removed
     * @param Name The astronaut's name (surname first format)
     * @return The astronaut's full name
     */
    private String generateName(String Name) {
        Name = Name.stripTrailing();
        String name;
        if (Name.contains(",")) {
            name = Utilities.match(Name, "(?<=^.+,\\s)[^,]+?(?=,|$)") +
                    " " + Utilities.match(Name, "^.+?(?=,\\s)") +
                    Utilities.match(Name, "(?<=,[^,]+,)\\s\\S+$");
        } else {
            name = Name;
        }
        return name
                .replaceAll("\\*", "")
                .replaceAll("\\s\\(\\S+\\)","")
                .replaceAll("\\s'.+'","")
                .replaceAll("Jr$", "Jr.");
    }

    /**
     * Returns the astronaut's commonly used name, including middle name, nickname, or initials, whichever is normally used
     * @param Name The astronaut's name (surname first format)
     * @return The astronaut's common name
     */
    private String generateCommonName(String Name) {
        Name = Name.stripTrailing();
        String name;
        if (Name.contains(" '")) {
            name = Utilities.match(Name, "(?<=\\s').+(?=')") +
                    (Utilities.match(Name, "(?<=\\s').+(?=')").contains(" ") ? "" :
                    " " + Utilities.match(Name, "^.+?(?=,\\s)"));
        } else if (Name.contains("*")) {
            name = Utilities.match(Name, "(?<=\\*).+?(?=,|\\s)") +
                    " " + Utilities.match(Name, "^.+?(?=,\\s)");
        } else if (Name.contains(",")) {
            name = Utilities.match(Name, "(?<=^.+,\\s)[^,]+?(?=\\s|$)") +
                    " " + Utilities.match(Name, "^.+?(?=,\\s)");
        } else {
            name = Name;
        }
        return name
                .replaceAll("\\*", "")
                .replaceAll("\\s\\(\\S+\\)","")
                .replaceAll("\\s'.+'","")
                .replaceAll("Jr$", "Jr.");
    }

    public String toString() {
        return this.name;
    }
}
