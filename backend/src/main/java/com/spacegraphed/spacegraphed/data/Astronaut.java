package com.spacegraphed.spacegraphed.data;

import com.spacegraphed.spacegraphed.util.Utilities;
import com.spacegraphed.spacegraphed.util.VagueDate;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Explanation at <a href="https://planet4589.org/space/astro/web/astrolist.html">List of space travellers</a>
 */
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

    public ArrayList<Ride> rides = new ArrayList<>();

    /**
     * Constructs an astronaut object with data from the "Flown Astronauts" list
     * @param fields A list of elements from one astronaut row
     */
    public Astronaut(List<String> fields) {
        astronautId = fields.get(0);
        name = generateName(fields.get(1));
        commonName = generateCommonName(fields.get(1));
        sex = fields.get(11);
        birthDate = VagueDate.parse(fields.get(3));
        deathDate = VagueDate.parse(fields.get(4));
        citizenship = consolidateCodes(fields.get(5).equals("?") ? null : fields.get(5).replace("?", ""));
        status = fields.get(7);
        numberOfFlights = Integer.parseInt(fields.get(8));
        numberOfFlightsIncludingAborts = Integer.parseInt(fields.get(9));
        duration = Utilities.parseDuration(fields.get(10));
        flag = fields.get(14);
    }

    /**
     * Returns the astronaut's full name, in its natural order, with any maiden names or nicknames removed
     *
     * @param Name The astronaut's name (surname first format)
     * @return The astronaut's full name
     */
    private static String generateName(String Name) {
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
     *
     * @param Name The astronaut's name (surname first format)
     * @return The astronaut's common name
     */
    private static String generateCommonName(String Name) {
        Name = Name.stripTrailing();
        String name;
        if (Name.contains(" '")) {
            name = Utilities.match(Name, "(?<=\\s').+(?=')") +
                    (Utilities.match(Name, "(?<=\\s').+(?=')").contains(" ") ? "" :
                            " " + Utilities.match(Name, "^.+?(?=,\\s)"));
        } else if (Name.contains("*")) {
            name = Utilities.match(Name, "(?<=\\*).+?(?=,|\\s|$)") +
                    " " + Utilities.match(Name, "^.+?(?=,\\s|$)");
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

    /**
     * Consolidates several different versions of a nation into its modern version.
     * For example, the USSR is simply considered to be Russia
     *
     * @param stateCode The {@code StateC} in the  GCAT Space Organizations Catalog
     * @return The preferred state code
     */
    private static String consolidateCodes(String stateCode) {
        HashMap<String, String> replacementCodes = new HashMap<>();
        replacementCodes.put("DD", "D");
        replacementCodes.put("DR", "D");
        replacementCodes.put("DX", "D");
        replacementCodes.put("SU", "RU");

        if (replacementCodes.containsKey(stateCode)) {
            return replacementCodes.get(stateCode);
        }
        return stateCode;
    }

    public String toString() {
        return name;
    }
}
