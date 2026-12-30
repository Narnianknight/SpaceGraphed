package com.spacegraphed.spacegraphed.resource.graph;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.spacegraphed.spacegraphed.data.Mission;
import com.spacegraphed.spacegraphed.data.Ride;
import com.spacegraphed.spacegraphed.util.Utilities;
import com.spacegraphed.spacegraphed.util.VagueDate;
import org.javatuples.Triplet;
import tools.jackson.core.type.TypeReference;

import java.io.Serializable;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

/**
 * An area graph displaying the number and nationality of astronauts in a domain (orbit or space station) over time.
 */
public class AstronautGraph implements Serializable {

    public String title;
    public Instant domainMinimum;
    public Instant domainMaximum;
    public int rangeMaximum = 0;
    public List<AstronautGraphSectionStack> data;

    /**
     * A vertical stack of graph sections between two dates
     */
    public static class AstronautGraphSectionStack implements Serializable {
        public List<Instant> renderRange = new ArrayList<>();
        public List<AstronautGraphSection> sections = new ArrayList<>();

        @JsonCreator
        public AstronautGraphSectionStack() {}

        private AstronautGraphSectionStack(VagueDate beginRender, VagueDate endRender) {
            this.renderRange.add(beginRender.toInstant());
            this.renderRange.add(endRender.toInstant());
        }

        private void add(AstronautGraphSection section) {
            this.sections.add(section);
        }
    }

    /**
     * A graph section of one astronaut
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class AstronautGraphSection implements Serializable {
        public List<Instant> dateRange = new ArrayList<>();
        public boolean isOngoing;
        public String name;
        public String citizenship;
        public String station;
        public String mission;
        public int flightRank;
        public Ride.Role role;

        @JsonCreator
        public AstronautGraphSection() {}

        private AstronautGraphSection(VagueDate beginDate, VagueDate endDate, String name, String citizenship, String station, String mission, int flightRank, Ride.Role role) {
            this.dateRange.add(beginDate.toInstant());
            this.dateRange.add(endDate.toInstant());
            this.isOngoing = endDate.isCurrent();
            this.name = name;
            this.citizenship = citizenship;
            if (!station.equals("-")) this.station = station;
            this.mission = mission;
            this.flightRank = flightRank;
            this.role = role;
        }
    }

    private static class DockingTimeComparator implements Comparator<Triplet<Ride, VagueDate, VagueDate>> {

        /**
         * Compares based on the time of launching or docking to the station (the first vague date in the triplet)
         *
         * @param ride1 the first object to be compared
         * @param ride2 the second object to be compared
         * @return the comparator value, that is the comparison of the first vague date in {@code ride1} with the
         *      * one in {@code ride2}, in order, returning the first non-zero result, and otherwise returning zero
         */
        @Override
        public int compare(Triplet<Ride, VagueDate, VagueDate> ride1, Triplet<Ride, VagueDate, VagueDate> ride2) {
            return ride1.getValue1().compareTo(ride2.getValue1());
        }
    }

    @JsonCreator
    public AstronautGraph() {}

    /**
     * Creates an Astronauts in orbit graph
     *
     * @param missions list of all missions
     */
    public AstronautGraph(List<Mission> missions) {

        LinkedHashSet<Ride> rideSet = new LinkedHashSet<>();
        for (Mission mission : missions) {
            if (!mission.designation.matches("\\d{4}-[AEFMS].+")) { // Exclude endoatmospheric flights, pad explosions, failures, mesospheric flights, and suborbital flights
                rideSet.addAll(mission.rides);
            }
        }

        ArrayList<Triplet<Ride, VagueDate, VagueDate>> orbitalRides = new ArrayList<>();
        for (Ride ride : rideSet) {
            VagueDate launchDate = ride.segments.getFirst().beginningDate;
            VagueDate landingDate = ride.segments.getLast().endDate;
            orbitalRides.add(new Triplet<>(ride, launchDate, landingDate));
        }

        createSectionStacks(orbitalRides);
        this.title = "Astronauts in orbit";
    }

    /**
     * Creates an Astronauts on space station graph
     *
     * @param missions list of all missions
     * @param station GCAT name of space station
     */
    public AstronautGraph(List<Mission> missions, String station) {

        LinkedHashSet<Ride> rideSet = new LinkedHashSet<>();
        for (Mission mission : missions) {
            if (mission.station.equals(station) && !mission.designation.contains("F")) { // Missions bound for a station but which failed to reach orbit have an "F" in the designation
                rideSet.addAll(mission.rides);
            }
        }

        if (station.equals("Salyut 3")) rideSet.removeIf(ride -> ride.getHsfTag().equals("S15")); // Salyut 3 mission that did not actually dock to Salyut 3
        if (station.equals("Salyut 5")) rideSet.removeIf(ride -> ride.getHsfTag().equals("S23")); // Salyut 5 mission that did not actually dock to Salyut 5
        if (station.equals("Salyut 6")) rideSet.removeIf(ride -> ride.getHsfTag().equals("S25")); // Salyut 6 mission that did not actually dock to Salyut 6
        if (station.equals("Salyut 6")) rideSet.removeIf(ride -> ride.getHsfTag().equals("S33")); // Salyut 6 mission that did not actually dock to Salyut 6
        if (station.equals("Salyut-7")) rideSet.removeIf(ride -> ride.getHsfTag().equals("T8")); // Salyut 7 mission that did not actually dock to Salyut 7
        if (station.equals("Mir")) rideSet.removeIf(ride -> ride.getHsfTag().equals("STS63")); // Mir mission that did not actually dock to Mir
        if (station.equals("ISS")) rideSet.removeIf(ride -> ride.getHsfTag().equals("STS125")); // GCAT data error

        Map<String, List<String>> stsDockingTimeData = Utilities.readJson("data/sts-docking-date-times.json", new TypeReference<Map<String, List<String>>>() {}); // STS rides to the ISS do not always have docking segments; Data from Wikipedia

        ArrayList<Triplet<Ride, VagueDate, VagueDate>> stationRides = new ArrayList<>();
        for (Ride ride : rideSet) {
            VagueDate dockingDate;
            VagueDate undockingDate;
            if (ride.segments.getFirst().isLanding()) {
                dockingDate = VagueDate.parse(stsDockingTimeData.get(ride.getHsfTag()).getFirst());
                undockingDate = VagueDate.parse(stsDockingTimeData.get(ride.getHsfTag()).getLast());
            } else if (!ride.segments.getFirst().isDocking()) { // Rides which do not have an expedition segment but land in a different spacecraft from launch. Only SZ24 as of 2026-12-30
                // Atrocious hack fix

                // Find docking date of other astronaut on the same mission
                try {
                    List<Ride> otherRides = ride.mission.rides
                            .stream()
                            .filter(otherRide -> otherRide.segments.getFirst().isDocking())
                            .toList();
                    if (otherRides.isEmpty()) {
                        throw new RuntimeException(String.format("No substitute launch segment found for expeditionless ride %s", ride));
                    }
                    dockingDate = otherRides.getFirst().segments.getFirst().endDate;
                } catch (RuntimeException e) {
                    e.printStackTrace();
                    continue;
                }

                // Find undocking date of other astronaut on the same landing craft
                try {
                    if (ride.segments.getLast().isLanding()) {
                        undockingDate = null;
                        for (Ride otherRide : rideSet) {
                            if (otherRide.segments.getLast().endSegment.equals(ride.segments.getLast().endSegment)) {
                                undockingDate = otherRide.segments.getLast().beginningDate;
                                break;
                            }
                        }
                        if (undockingDate == null) {
                            throw new RuntimeException(String.format("No substitute landing segment found for expeditionless ride %s", ride));
                        }
                    } else if (ride.segments.getLast().isInOrbit()) {
                        undockingDate = ride.segments.getLast().endDate;
                    } else {
                        continue;
                    }
                } catch (RuntimeException e) {
                    e.printStackTrace();
                    continue;
                }
            } else if (ride.segments.getLast().isInOrbit()) {
                dockingDate = ride.segments.getFirst().endDate;
                undockingDate = ride.segments.getLast().endDate;
            } else {
                dockingDate = ride.segments.getFirst().endDate;
                undockingDate = ride.segments.getLast().beginningDate;
            }
            stationRides.add(new Triplet<>(ride, dockingDate, undockingDate));
        }
        stationRides.sort(new DockingTimeComparator()); // Probably not necessary. Would only change order if a mission docked to a station before a mission that launched before it did

        createSectionStacks(stationRides);
        this.title = getTitle(station);
    }

    /**
     * @param station the GCAT name of the space station
     * @return the title of the graph page
     */
    private String getTitle(String station) {
        return switch (station) {
            case "Salyut-1" -> "Astronauts on Salyut 1";
            case "Skylab 1" -> "Astronauts on Skylab";
            case "Salyut 3" -> "Astronauts on Salyut 3";
            case "Salyut 4" -> "Astronauts on Salyut 4";
            case "Salyut 5" -> "Astronauts on Salyut 5";
            case "Salyut 6" -> "Astronauts on Salyut 6";
            case "Salyut-7" -> "Astronauts on Salyut 7";
            case "Mir" -> "Astronauts on Mir";
            case "ISS" -> "Astronauts on the International Space Station";
            case "TG1" -> "Astronauts on Tiangong 1";
            case "TG2" -> "Astronauts on Tiangong 2";
            case "TG" -> "Astronauts on the Tiangong Space Station";
            default -> "";
        };
    }

    /**
     * Compiles the information from the rides into section stacks and metadata
     *
     * @param domainRides rides to the relevant domain (orbit or a station) and their beginning and ending vague dates
     */
    private void createSectionStacks(ArrayList<Triplet<Ride, VagueDate, VagueDate>> domainRides) {
        LinkedHashMap<VagueDate, AstronautGraphSectionStack> sectionStacks = new LinkedHashMap<>();
        List<Triplet<Ride, VagueDate, VagueDate>> astronautsInDomainBuffer = new ArrayList<>();

        VagueDate lastSectionTransition = domainRides.getFirst().getValue1();

        boolean domainIsCurrent = false;
        for (Triplet<Ride, VagueDate, VagueDate> ride : domainRides) {
            VagueDate incomingDate = ride.getValue1();

            updateSectionStacks(lastSectionTransition, incomingDate, astronautsInDomainBuffer, sectionStacks);
            lastSectionTransition = incomingDate;

            astronautsInDomainBuffer.add(ride);

            if (ride.getValue2().isCurrent()) {
                domainIsCurrent = true;
            }
        }
        updateSectionStacks(lastSectionTransition, VagueDate.now(), astronautsInDomainBuffer, sectionStacks);

        this.data = new ArrayList<>(sectionStacks.values());
        this.domainMinimum = this.data.getFirst().renderRange.getFirst().atZone(ZoneOffset.UTC).minusDays(1).toInstant(); // Render one day before first launch
        this.domainMaximum = this.data.getLast().renderRange.getLast();
        if (!domainIsCurrent) { // Only render one extra day if no one is in the domain
            this.domainMaximum = this.domainMaximum.atZone(ZoneOffset.UTC).plusDays(1).toInstant();
        }
    }

    /**
     * Checks if any astronauts in the buffer undocked before the current date, remove them, and creates graph section stacks up to the current date.
     *
     * @param lastSectionTransition the end of the previously completed section stack
     * @param currentDate the date to check against. Usually the docking date of the next astronaut in the list
     * @param astronautsInDomainBuffer astronauts on station at the current date
     * @param sectionStacks map of {@code AstronautGraphSectionStack}s
     */
    private void updateSectionStacks(VagueDate lastSectionTransition, VagueDate currentDate, List<Triplet<Ride, VagueDate, VagueDate>> astronautsInDomainBuffer, LinkedHashMap<VagueDate, AstronautGraphSectionStack> sectionStacks) {
        while (!allInBufferRemainInDomain(astronautsInDomainBuffer, currentDate)) {
            VagueDate earliestExitDate = currentDate;
            for (Triplet<Ride, VagueDate, VagueDate> bufferEntry : astronautsInDomainBuffer) {
                if (bufferEntry.getValue2().isBefore(earliestExitDate)) {
                    earliestExitDate = bufferEntry.getValue2();
                }
            }
            if (earliestExitDate.isBefore(currentDate)) {
                buildSectionStack(lastSectionTransition, earliestExitDate, astronautsInDomainBuffer, sectionStacks);
                lastSectionTransition = earliestExitDate;

                VagueDate finalEarliestExit = earliestExitDate;
                astronautsInDomainBuffer.removeIf(entry -> entry.getValue2().equals(finalEarliestExit));
            }
        }

        if (lastSectionTransition.isBefore(currentDate) && !astronautsInDomainBuffer.isEmpty()) {
            buildSectionStack(lastSectionTransition, currentDate, astronautsInDomainBuffer, sectionStacks);
        }
    }

    /**
     * Creates graph sections for all astronauts in the buffer between two dates
     *
     * @param beginningDate the beginning of the graph section
     * @param endDate the end of the graph section
     * @param astronautsInDomainBuffer astronauts on station at the current date
     * @param sectionStacks map of {@code AstronautGraphSectionStack}s
     */
    private void buildSectionStack(VagueDate beginningDate, VagueDate endDate, List<Triplet<Ride, VagueDate, VagueDate>> astronautsInDomainBuffer, LinkedHashMap<VagueDate, AstronautGraphSectionStack> sectionStacks) {
        sectionStacks.put(beginningDate, new AstronautGraphSectionStack(beginningDate, endDate));
        for (Triplet<Ride, VagueDate, VagueDate> bufferEntry : astronautsInDomainBuffer) {
            Ride ride = bufferEntry.getValue0();
            sectionStacks.get(beginningDate).add(new AstronautGraphSection(
                    bufferEntry.getValue1(),
                    bufferEntry.getValue2(),
                    ride.astronaut.commonName,
                    ride.astronaut.citizenship,
                    cleanStationName(ride.mission.station),
                    ride.mission.name,
                    ride.mission.rides.indexOf(ride),
                    ride.role
            ));
        }
        this.rangeMaximum = Math.max(this.rangeMaximum, astronautsInDomainBuffer.size());
    }

    /**
     * @param station the GCAT name of the space station
     * @return the clean name of the space station
     */
    private String cleanStationName(String station) {
        return switch (station) {
            case "Salyut-1" -> "Salyut 1";
            case "Skylab 1" -> "Skylab";
            case "Salyut-7" -> "Salyut 7";
            case "ISS" -> "International Space Station";
            case "TG1" -> "Tiangong 1";
            case "TG2" -> "Tiangong 2";
            case "TG" -> "Tiangong Space Station";
            default -> station;
        };
    }

    /**
     * Checks whether all astronauts in the buffer were still on station at a given date.
     *
     * @param astronautsInDomainBuffer astronauts on station
     * @param date the date to check
     * @return false if at least one astronaut undocked before {@code date}
     */
    private boolean allInBufferRemainInDomain(List<Triplet<Ride, VagueDate, VagueDate>> astronautsInDomainBuffer, VagueDate date) {
        for (Triplet<Ride, VagueDate, VagueDate> bufferEntry : astronautsInDomainBuffer) {
            if (bufferEntry.getValue2().isBefore(date)) {
                return false;
            }
        }
        return true;
    }
}
