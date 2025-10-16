package com.spacegraphed.spacegraphed.data;

import com.spacegraphed.spacegraphed.graph.AstronautGraph;
import com.spacegraphed.spacegraphed.util.Network;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeMap;
import java.util.function.Function;

public class Data {

    private static final String ASTRONAUT_URL = "https://planet4589.org/space/astro/tsv/astro.tsv";
    private static final String MISSION_URL = "https://planet4589.org/space/astro/tsv/missions.tsv";
    private static final String ORGANIZATION_URL = "https://planet4589.org/space/gcat/tsv/tables/orgs.tsv";
    private static final String RIDE_URL = "https://planet4589.org/space/astro/tsv/rides.tsv";
    private static final String SEGMENT_URL = "https://planet4589.org/space/astro/tsv/segments.tsv";

    public static AstronautGraph buildDataset() {
        ArrayList<Astronaut> astronauts = buildDataArrayList(ASTRONAUT_URL, Astronaut::new);
        ArrayList<Mission> missions = buildDataArrayList(MISSION_URL, Mission::new);
        ArrayList<Organization> countries = buildDataArrayList(ORGANIZATION_URL, Organization::new);
        ArrayList<Ride> rides = buildDataArrayList(RIDE_URL, Ride::new);
        ArrayList<Segment> segments = buildDataArrayList(SEGMENT_URL, Segment::new);

        TreeMap<String, Astronaut> astronautTreeMap = new TreeMap<>();
        TreeMap<String, Mission> missionTreeMap = new TreeMap<>();
        TreeMap<String, Ride> rideTreeMap = new TreeMap<>();
        astronauts.forEach(astronaut -> astronautTreeMap.put(astronaut.astronautId, astronaut));
        missions.forEach(mission -> missionTreeMap.put(mission.hsfId, mission));
        rides.forEach(ride -> rideTreeMap.put(ride.rideRoleCode, ride));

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

        // Remove non-country organizations and consolidate country versions
        countries.removeIf(organization -> !organization.type.equals("CY") || List.of("DD", "DR", "DX", "SU").contains(organization.stateCode));

        // Remove chimpanzees
        astronauts.removeIf(astronaut -> astronaut.astronautId.startsWith("AA"));
        rides.removeIf(ride -> {
            boolean isNotHuman = ride.astronautId.startsWith("AA");
            if (isNotHuman) missions.remove(ride.mission);
            return isNotHuman;
        });
        segments.removeIf(segment -> segment.ride == null || segment.ride.astronautId.startsWith("AA"));

        AstronautGraph astronautsOnIss = new AstronautGraph(segments, "ISS");
        return astronautsOnIss;
    }

    private static <T> ArrayList<T> buildDataArrayList(String url, Function<List<String>, T> constructor) {
        ArrayList<T> items = new ArrayList<>();
        Network.getGcatData(url).forEach(row -> items.add(constructor.apply(row)));
        return items;
    }
}
