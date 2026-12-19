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
        this.astronautId = fields.get(0);
        this.name = generateName(fields.get(1)
                .replace("Al-Saud,Sultan ibn Salman ibn Abdulaziz", "Al-Saud, Sultan ibn Salman ibn Abdulaziz") // GCAT error
                .replace("Overmyer,  Robert Franklyn", "Overmyer, Robert Franklyn") // GCAT error
        );
        this.commonName = generateCommonName(fields.get(1)
                .replace("Al-Saud,Sultan ibn Salman ibn Abdulaziz", "Al-Saud, Sultan ibn Salman ibn Abdulaziz") // GCAT error
                .replace("Overmyer,  Robert Franklyn", "Overmyer, Robert Franklyn") // GCAT error
        );
        this.sex = fields.get(11);
        this.birthDate = VagueDate.parse(fields.get(3));
        this.deathDate = VagueDate.parse(fields.get(4));
        this.citizenship = consolidateCodes(fields.get(5).equals("?") ? null : fields.get(5).replace("?", ""));
        this.status = fields.get(7);
        this.numberOfFlights = Integer.parseInt(fields.get(8));
        this.numberOfFlightsIncludingAborts = Integer.parseInt(fields.get(9));
        this.duration = Utilities.parseDuration(fields.get(10));
        this.flag = fields.get(14);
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
            name = Utilities.match(Name, "(?<=^.+,\\s)[^,]+?(?=,|$)") + // First name
                    " " + Utilities.match(Name, "^.+?(?=,\\s)") + // Surname
                    Utilities.match(Name, "(?<=,[^,]+,)\\s\\S+$"); // Suffix
        } else {
            name = Name;
        }
        return name
                .replaceAll("\\*", "") // Remove commonly-used middle name marker
                .replaceAll("\\s\\(\\S+\\)","") // Remove maiden name
                .replaceAll("\\s'.+'","") // Remove nickname
                .replaceAll("Jr$", "Jr."); // Add . to Jr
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
            name = Utilities.match(Name, "(?<=\\s').+(?=')") + // Nickname, used as first
                    (Utilities.match(Name, "(?<=\\s').+(?=')").contains(" ") ? "" :  // Omit surname if nickname includes first and last name
                            " " + Utilities.match(Name, "^.+?(?=,\\s)")); // Surname
        } else if (Name.contains("*")) {
            name = Utilities.match(Name, "(?<=\\*).+?(?=,|\\s|$)") + // Middle name, used as first
                    " " + Utilities.match(Name, "^.+?(?=,\\s|$)"); // Surname
        } else if (Name.contains(",")) {
            name = Utilities.match(Name, "(?<=^.+,\\s)[^,]+?(?=\\s|$)") + // First name
                    " " + Utilities.match(Name, "^.+?(?=,\\s)"); // Surname
        } else {
            name = Name;
        }
        return name
                .replaceAll("\\*", "") // Remove commonly-used middle name marker
                .replaceAll("\\s\\(\\S+\\)","") // Remove maiden name
                .replaceAll("\\s'.+'","") // Remove nickname
                .replaceAll("Jr$", "Jr."); // Add . to Jr
    }

    /**
     * Consolidates several different versions of a nation into its modern version.
     * For example, East Germany is simply considered to be Germany
     *
     * @param stateCode The {@code StateC} in the  GCAT Space Organizations Catalog
     * @return The preferred state code
     */
    private static String consolidateCodes(String stateCode) {
        HashMap<String, String> replacementCodes = new HashMap<>();
        replacementCodes.put("DD", "D");
        replacementCodes.put("DR", "D");
        replacementCodes.put("DX", "D");

        if (replacementCodes.containsKey(stateCode)) {
            return replacementCodes.get(stateCode);
        }
        return stateCode;
    }

    public String toString() {
        return this.name;
    }
}
