package com.spacegraphed.spacegraphed.data;

import com.spacegraphed.spacegraphed.util.Network;
import com.spacegraphed.spacegraphed.util.VagueDate;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.*;
import java.util.function.Function;

public class Data {
    public static VagueDate gcatLastUpdate = VagueDate.parse("0");

    public static List<Astronaut> astronauts = null;
    public static List<Mission> missions = null;
    public static List<Organization> countries = null;
    public static List<Ride> rides = null;
    public static List<Segment> segments = null;

    public static Map<String, String> countryCodes = new TreeMap<>();

    private static final String ASTRONAUT_URL = "https://planet4589.org/space/astro/tsv/astro.tsv";
    private static final String MISSION_URL = "https://planet4589.org/space/astro/tsv/missions.tsv";
    private static final String ORGANIZATION_URL = "https://planet4589.org/space/gcat/tsv/tables/orgs.tsv";
    private static final String RIDE_URL = "https://planet4589.org/space/astro/tsv/rides.tsv";
    private static final String SEGMENT_URL = "https://planet4589.org/space/astro/tsv/segments.tsv";

    public static void buildDataset() {
        astronauts = buildDataArrayList(ASTRONAUT_URL, Astronaut::new);
        missions = buildDataArrayList(MISSION_URL, Mission::new); // TODO: Error log new station
        countries = buildDataArrayList(ORGANIZATION_URL, Organization::new);
        rides = buildDataArrayList(RIDE_URL, Ride::new);
        segments = buildDataArrayList(SEGMENT_URL, Segment::new);

        TreeMap<String, Astronaut> astronautTreeMap = new TreeMap<>();
        TreeMap<String, Mission> missionTreeMap = new TreeMap<>();
        TreeMap<String, Ride> rideTreeMap = new TreeMap<>();
        astronauts.forEach(astronaut -> astronautTreeMap.put(astronaut.astronautId, astronaut));
        missions.forEach(mission -> missionTreeMap.put(mission.hsfId, mission));
        rides.forEach(ride -> rideTreeMap.put(ride.roleCode, ride));

        for (Ride ride : rides) {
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
        countries.removeIf(organization -> !organization.type.equals("CY") || List.of("DD", "DR", "DX", "SU").contains(organization.stateCode) || organization.name.equals("Tuva"));

        // Remove chimpanzees
        astronauts.removeIf(astronaut -> astronaut.astronautId.startsWith("AA"));
        rides.removeIf(ride -> {
            boolean isNotHuman = ride.astronautId.startsWith("AA");
            if (isNotHuman) missions.remove(ride.mission);
            return isNotHuman;
        });
        segments.removeIf(segment -> segment.ride == null || segment.ride.astronautId.startsWith("AA"));

        for (Organization country : countries) {
            countryCodes.put(country.stateCode, country.name);
        }
    }

    /**
     * Creates a list of {@code T} from the corresponding GCAT tsv resource using {@code T}'s constructor
     *
     * @param url the URL of the GCAT resource
     * @param constructor the constructor of {@code T}, which takes the entries of a GCAT tsv file row
     * @return a list of {@code T}
     * @param <T> A GCAT datatype, e.g. astronaut, mission, ride
     */
    private static <T> List<T> buildDataArrayList(String url, Function<List<String>, T> constructor) {
        List<T> items = new ArrayList<>();
        Network.getGcatData(url).forEach(row -> items.add(constructor.apply(row)));
        return items;
    }

    /**
     * Returns a {@code T}, parsed from a json file
     *
     * @param fileName the name of the file in the {@code resources} directory
     * @param typeReference class of {@code T}
     * @return a {@code T} matching the json file
     * @param <T> the type of the object the json represents
     */
    public static <T> T readJson(String fileName, TypeReference<T> typeReference) {
        return new ObjectMapper().readValue(new File("src/main/resources/" + fileName), typeReference);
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
