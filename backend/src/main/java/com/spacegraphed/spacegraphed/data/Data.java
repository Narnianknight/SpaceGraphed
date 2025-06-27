package com.spacegraphed.spacegraphed.data;

import com.spacegraphed.spacegraphed.util.Network;

import java.util.List;
import java.util.TreeMap;
import java.util.function.Function;

public class Data {

    private static final String ASTRONAUT_URL = "https://planet4589.org/space/astro/tsv/astro.tsv";
    private static final String MISSION_URL = "https://planet4589.org/space/astro/tsv/missions.tsv";
    private static final String RIDE_URL = "https://planet4589.org/space/astro/tsv/rides.tsv";
    private static final String SEGMENT_URL = "https://planet4589.org/space/astro/tsv/segments.tsv";

    public static void buildDataset() {
        TreeMap<String, Astronaut> astronauts = buildDataHashMap(ASTRONAUT_URL, 0, Astronaut::new);
        TreeMap<String, Mission> missions = buildDataHashMap(MISSION_URL, 0, Mission::new);
        TreeMap<String, Ride> rides = buildDataHashMap(RIDE_URL, 3, Ride::new);
        TreeMap<String, Segment> segments = buildDataHashMap(SEGMENT_URL, 2, Segment::new);

        for (Ride ride : rides.values()) {
            ride.mission = missions.get(ride.hsfId);
            ride.mission.rides.add(ride);

            ride.astronaut = astronauts.get(ride.astronautId);
            ride.astronaut.rides.add(ride);
        }

        for (Segment segment : segments.values()) {
            segment.ride = rides.get(segment.rideRoleCode);
            segment.ride.segments.add(segment);
        }

        // Remove chimpanzees
        astronauts.keySet().removeIf(astronautID -> astronautID.startsWith("AA"));
        missions.keySet().removeIf(hsfId -> missions.get(hsfId).rides.getFirst().astronautId.startsWith("AA"));
        segments.keySet().removeIf(segRoleCode -> segments.get(segRoleCode).ride.astronautId.startsWith("AA"));
        rides.keySet().removeIf(roleCode -> rides.get(roleCode).astronautId.startsWith("AA"));
    }

    // Remove chimpanzees
    private static <T> TreeMap<String, T> buildDataHashMap(String url, int primaryIdColumn, Function<List<String>, T> constructor) {
        TreeMap<String, T> items = new TreeMap<>();
        Network.getGcatDdata(url).forEach(row -> items.put(row.get(primaryIdColumn), constructor.apply(row)));
        return items;
    }
}
