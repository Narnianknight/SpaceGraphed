package com.spacegraphed.spacegraphed.data;

import java.util.HashMap;
import java.util.List;

/**
 * Explanation at <a href="https://planet4589.org/space/gcat/web/orgs/index.html">Space Organizations</a>
 */
public class Organization {

    public final String code;
    public final String stateCode;
    public final String type;
    public final String name;

    /**
     * Constructs an organization object with data from the GCAT "Space Organizations" list
     * @param fields A list of elements from one organization row
     */
    public Organization(List<String> fields) {
        this.code = fields.get(0);
        this.stateCode = fields.get(2);
        this.type = fields.get(3);
        this.name = cleanNames(fields.get(14));
    }

    /**
     * Renames several nations to a nicer-to-read format
     * @param name The ShortEName in GCAT
     * @return The preferred name
     */
    private static String cleanNames(String name) {
        HashMap<String, String> replacementNames = new HashMap<>();
        replacementNames.put("PR Bulgaria", "Bulgaria");
        replacementNames.put("BVI", "British Virgin Islands");
        replacementNames.put("DR Congo", "Democratic Republic of Congo");
        replacementNames.put("Marshall Is.", "Marshall Islands");
        replacementNames.put("UAE", "United Arab Emirates");
        replacementNames.put("UK", "United Kingdom");
        replacementNames.put("USA", "United States");

        if (replacementNames.containsKey(name)) {
            return replacementNames.get(name);
        }
        return name;
    }
}
