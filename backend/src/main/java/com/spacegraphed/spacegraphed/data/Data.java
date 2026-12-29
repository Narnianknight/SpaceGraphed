package com.spacegraphed.spacegraphed.data;

import com.spacegraphed.spacegraphed.cache.JsonCache;
import com.spacegraphed.spacegraphed.util.Network;
import com.spacegraphed.spacegraphed.util.VagueDate;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;

import java.io.IOException;
import java.util.*;
import java.util.function.Function;

public class Data {
    public static VagueDate gcatLastUpdate = VagueDate.parse("0");
    private static boolean dataIsNull = true;

    public static List<Astronaut> astronauts = null;
    public static List<Mission> missions = null;
    public static List<Organization> countries = null;
    public static List<Ride> rides = null;
    public static List<Role> roles = null;
    public static List<Segment> segments = null;

    public static Map<String, String> countryCodes = new TreeMap<>();

    private static final String ASTRONAUT_URL = "https://planet4589.org/space/astro/tsv/astro.tsv";
    private static final String MISSION_URL = "https://planet4589.org/space/astro/tsv/missions.tsv";
    private static final String ORGANIZATION_URL = "https://planet4589.org/space/gcat/tsv/tables/orgs.tsv";
    private static final String RIDE_URL = "https://planet4589.org/space/astro/tsv/rides.tsv";
    private static final String ROLE_URL = "https://planet4589.org/space/astro/tsv/roletags.tsv";
    private static final String SEGMENT_URL = "https://planet4589.org/space/astro/tsv/segments.tsv";

    /**
     * Builds the dataset from GCAT.
     * If there is an error of any sort (e.g. network or dataset building),
     * it retrieves cached raw data and tries building again.
     * If there is an error building with the cached raw data and there is no built dataset in memory,
     * the program terminates.
     */
    public static void buildDataset() {

        List<List<String>> astronautsLines;
        List<List<String>> missionsLines;
        List<List<String>> organizationsLines;
        List<List<String>> ridesLines;
        List<List<String>> rolesLines;
        List<List<String>> segmentsLines;

        try {
            astronautsLines = getRawDataList("astronauts", ASTRONAUT_URL);
            missionsLines = getRawDataList("missions", MISSION_URL);
            organizationsLines = getRawDataList("organizations", ORGANIZATION_URL);
            ridesLines = getRawDataList("rides", RIDE_URL);
            rolesLines = getRawDataList("roles", ROLE_URL);
            segmentsLines = getRawDataList("segments", SEGMENT_URL);

            buildDataSet(astronautsLines, missionsLines, organizationsLines, ridesLines, rolesLines, segmentsLines);
        } catch (Exception e) {
            e.printStackTrace();

            try {
                astronautsLines = JsonCache.readFromCache("data/astronauts.json", new TypeReference<ArrayList<List<String>>>() {});
                missionsLines = JsonCache.readFromCache("data/missions.json", new TypeReference<ArrayList<List<String>>>() {});
                organizationsLines = JsonCache.readFromCache("data/organizations.json", new TypeReference<ArrayList<List<String>>>() {});
                ridesLines = JsonCache.readFromCache("data/rides.json", new TypeReference<ArrayList<List<String>>>() {});
                rolesLines = JsonCache.readFromCache("data/roles.json", new TypeReference<ArrayList<List<String>>>() {});
                segmentsLines = JsonCache.readFromCache("data/segments.json", new TypeReference<ArrayList<List<String>>>() {});

                buildDataSet(astronautsLines, missionsLines, organizationsLines, ridesLines, rolesLines, segmentsLines);
            } catch (IOException exception) {
                e.printStackTrace();
                if (dataIsNull) System.exit(74);
            }
        }
    }

    /**
     * Performs the following operations on the data
     * <ul>
     *     <li>Creates objects from raw data</li>
     *     <li>Provides rides, roles, astronauts, missions, and segments references to each other</li>
     *     <li>Sorts segments</li>
     *     <li>Removes non-country organizations and consolidates historical country states</li>
     *     <li>Removes chimpanzee astronaut entries</li>
     * </ul>
     * If these are successful, it assigns the data to the public data references,
     * caches them, and invalidates cached data dependent on the dataset.
     */
    private static void buildDataSet(List<List<String>> astronautsLines,
                                     List<List<String>> missionsLines,
                                     List<List<String>> organizationsLines,
                                     List<List<String>> ridesLines,
                                     List<List<String>> rolesLines,
                                     List<List<String>> segmentsLines
    ) throws IOException {
        List<Astronaut> astronauts = buildDataList(astronautsLines, Astronaut::new);
        List<Mission> missions = buildDataList(missionsLines, Mission::new);
        List<Organization> organizations = buildDataList(organizationsLines, Organization::new);
        List<Ride> rides = buildDataList(ridesLines, Ride::new);
        List<Role> roles = buildDataList(rolesLines, Role::new);
        List<Segment> segments = buildDataList(segmentsLines, Segment::new);

        TreeMap<String, Astronaut> astronautTreeMap = new TreeMap<>();
        TreeMap<String, Mission> missionTreeMap = new TreeMap<>();
        TreeMap<String, Ride> rideTreeMap = new TreeMap<>();
        TreeMap<String, Role> roleTreeMap = new TreeMap<>();
        astronauts.forEach(astronaut -> astronautTreeMap.put(astronaut.astronautId, astronaut));
        missions.forEach(mission -> missionTreeMap.put(mission.hsfId, mission));
        rides.forEach(ride -> rideTreeMap.put(ride.roleCode, ride));
        roles.forEach(role -> roleTreeMap.put(role.tag, role));

        for (Ride ride : rides) {
            Role role = roleTreeMap.get(ride.getBaseRoleTag());
            ride.role = ride.roleTagHasNumber() ? new Ride.Role(ride.getRoleTagNumber(), role) : new Ride.Role(role);

            ride.mission = missionTreeMap.get(ride.hsfId);
            if (ride.mission != null) {
                ride.mission.rides.add(ride);
            }

            ride.astronaut = astronautTreeMap.get(ride.astronautId);
            if (ride.astronaut != null) {
                ride.astronaut.rides.add(ride);
            }
        }

        for (Segment segment : segments) {
            segment.ride = rideTreeMap.get(segment.rideRoleCode);
            if (segment.ride != null) {
                segment.ride.segments.add(segment);
            }
        }

        Collections.sort(segments);

        // Remove non-country organizations and consolidate country versions (Germany, USSR)) and data error (Tuva)
        List<Organization> countries = new ArrayList<>(organizations);
        countries.removeIf(organization -> !organization.type.equals("CY") || List.of("DD", "DR", "DX", "SU").contains(organization.stateCode) || organization.name.equals("Tuva"));

        // Remove chimpanzees
        astronauts.removeIf(astronaut -> astronaut.astronautId.startsWith("AA"));
        rides.removeIf(ride -> {
            boolean isNotHuman = ride.astronautId.startsWith("AA");
            if (isNotHuman) missions.remove(ride.mission);
            return isNotHuman;
        });
        segments.removeIf(segment -> segment.ride == null || segment.ride.astronautId.startsWith("AA"));

        for (Organization country : organizations) {
            countryCodes.put(country.code, country.name);
        }

        Data.astronauts = astronauts;
        Data.missions = missions;
        Data.countries = countries;
        Data.rides = rides;
        Data.roles = roles;
        Data.segments = segments;
        dataIsNull = false;

        JsonCache.writeToCache("data/astronauts.json", astronautsLines);
        JsonCache.writeToCache("data/missions.json", missionsLines);
        JsonCache.writeToCache("data/organizations.json", organizationsLines);
        JsonCache.writeToCache("data/rides.json", ridesLines);
        JsonCache.writeToCache("data/roles.json", rolesLines);
        JsonCache.writeToCache("data/segments.json", segmentsLines);

        JsonCache.deleteCache("resource");
    }

    /**
     * Creates a list of lists of strings from the corresponding GCAT tsv resource.
     * If the resource is not available from the network, a cached copy is used
     *
     * @param name the name of the list
     * @param url the URL of the GCAT resource
     * @return a list of lists of strings
     */
    private static List<List<String>> getRawDataList(String name, String url) throws IOException {
        ArrayList<List<String>> lines;
        String pathName = String.format("data/%s.json", name);
        try {
            lines = Network.getGcatData(url);
        } catch (JacksonException | InterruptedException e) {
            lines = JsonCache.readFromCache(pathName, new TypeReference<ArrayList<List<String>>>() {});
        }

        return lines;
    }

    /**
     * Creates a list of objects of type {@code T} from a list of lists of strings using {@code T}'s constructor.
     *
     * @param lines raw data in the form of a list of lists of strings
     * @param constructor the constructor of {@code T}, which takes the entries of a GCAT tsv file row
     * @return a list of {@code T}
     * @param <T> A GCAT datatype, e.g. astronaut, mission, ride
     */
    private static <T> List<T> buildDataList(List<List<String>> lines, Function<List<String>, T> constructor) {
        List<T> items = new ArrayList<>();
        lines.forEach(row -> items.add(constructor.apply(row)));
        return items;
    }

    /**
     * Converts the url version of a space station's name (salyut-3) to the GCAT version (Salyut 3)
     *
     * @param stationUrlForm the url version of a space station's name
     * @return the GCAT version of a space station's name
     */
    public static String getGcatStationName(String stationUrlForm) {
        return switch (stationUrlForm) {
            case "salyut-1" -> "Salyut-1";
            case "skylab" -> "Skylab 1";
            case "salyut-3" -> "Salyut 3";
            case "salyut-4" -> "Salyut 4";
            case "salyut-5" -> "Salyut 5";
            case "salyut-6" -> "Salyut 6";
            case "salyut-7" -> "Salyut-7";
            case "mir" -> "Mir";
            case "iss" -> "ISS";
            case "tiangong-1" -> "TG1";
            case "tiangong-2" -> "TG2";
            case "tiangong" -> "TG";
            default -> throw new IllegalArgumentException("Unexpected value: " + stationUrlForm);
        };
    }
}
