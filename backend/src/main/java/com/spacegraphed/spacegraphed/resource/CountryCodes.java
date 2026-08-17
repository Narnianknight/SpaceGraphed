package com.spacegraphed.spacegraphed.resource;

import com.spacegraphed.spacegraphed.data.Organization;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * A map mapping country codes to short English names
 */
public class CountryCodes {

    public final Map<String, String> countryCodes = new TreeMap<>();

    public CountryCodes(List<Organization> countries) {
        for (Organization country : countries) {
            countryCodes.put(country.stateCode, country.name);
        }
    }
}
