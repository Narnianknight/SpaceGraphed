package com.spacegraphed.spacegraphed.graph;

import com.spacegraphed.spacegraphed.SpaceGraphedApplication;
import com.spacegraphed.spacegraphed.data.Segment;
import com.spacegraphed.spacegraphed.util.VagueDate;
import org.javatuples.Pair;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;

public class AstronautGraph {

    public int rangeMaximum;
    public ArrayList<AstronautGraphSegment> data;

    public static class AstronautGraphSegment {
        public ArrayList<LocalDateTime> renderRange = new ArrayList<>();
        public ArrayList<LocalDateTime> dateRange = new ArrayList<>();
        public String name;
        public String citizenship;
        public String mission;
        public int index;

        private AstronautGraphSegment(VagueDate beginRender, VagueDate endRender, VagueDate beginDate, VagueDate endDate, String name, String citizenship, String mission, int index) {
            renderRange.add(beginRender.toLocalDateTime());
            renderRange.add(endRender.toLocalDateTime());
            dateRange.add(beginDate.toLocalDateTime());
            dateRange.add(endDate.toLocalDateTime());
            this.name = name;
            this.citizenship = citizenship;
            this.mission = mission;
            this.index = index;
        }
    }

    public AstronautGraph(ArrayList<Segment> segments, String domain) {
        rangeMaximum = 0;
        data = new ArrayList<>();

        LinkedHashMap<String, Pair<VagueDate, Segment>> astronautsInDomainBuffer = new LinkedHashMap<>();

        VagueDate lastUndockingDate = null;
        for (Segment segment : segments) {
            if (segment.dockedWith(domain)) {
                astronautsInDomainBuffer.put(segment.rideRoleCode, new Pair<>(segment.endDate, segment));
            } else if ((segment.isLanding() || segment.isInOrbit()) && astronautsInDomainBuffer.containsKey(segment.rideRoleCode)) {
                lastUndockingDate = buildGraphSegmentStack(segment, astronautsInDomainBuffer, lastUndockingDate);
            }
        }
    }

    private VagueDate buildGraphSegmentStack(Segment landingSegment, LinkedHashMap<String, Pair<VagueDate, Segment>> astronautsInDomainBuffer, VagueDate lastUndockingDate) {
        if (landingSegment.beginningDate.equals(lastUndockingDate) && !landingSegment.isInOrbit()) {
            astronautsInDomainBuffer.remove(landingSegment.rideRoleCode);
            return lastUndockingDate;
        }

        boolean allSoFarRemainInDomain = true;
        int bufferIndex = 0;
        for (String roleCode : astronautsInDomainBuffer.keySet()) {
            bufferIndex++;
            Segment segment = astronautsInDomainBuffer.get(roleCode).getValue1();

            if (segment.ride.segments.getLast().beginningDate.equals(landingSegment.beginningDate)) {
                allSoFarRemainInDomain = false;
                lastUndockingDate = landingSegment.beginningDate;
            }
            if (allSoFarRemainInDomain) continue;

            AstronautGraphSegment astronautGraphSegment = new AstronautGraphSegment(
                    astronautsInDomainBuffer.get(roleCode).getValue0(),
                    (landingSegment.rideRoleCode.equals(roleCode) && landingSegment.isInOrbit()) ? SpaceGraphedApplication.gcatLastUpdate : lastUndockingDate,
                    segment.endDate,
                    (landingSegment.rideRoleCode.equals(roleCode) && landingSegment.isInOrbit()) ? SpaceGraphedApplication.gcatLastUpdate : segment.ride.segments.getLast().beginningDate,
                    segment.ride.astronaut.commonName,
                    segment.ride.astronaut.citizenship,
                    segment.ride.mission.name,
                    bufferIndex
            );

            astronautsInDomainBuffer.put(roleCode, new Pair<>(lastUndockingDate, segment));
            data.add(astronautGraphSegment);
            rangeMaximum = Math.max(rangeMaximum, bufferIndex);
        }
        if (!landingSegment.isInOrbit()) {
            astronautsInDomainBuffer.remove(landingSegment.rideRoleCode);
        }
        return lastUndockingDate;
    }
}
