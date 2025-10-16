package com.spacegraphed.spacegraphed.graph;

import com.spacegraphed.spacegraphed.data.Segment;
import com.spacegraphed.spacegraphed.util.VagueDate;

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

        LinkedHashMap<String, Segment> astronautInDomainBuffer = new LinkedHashMap<>();

        for (Segment segment : segments) {
            if (segment.dockedWith(domain)) {
                astronautInDomainBuffer.put(segment.rideRoleCode, segment);
            } else if (segment.isLanding() && astronautInDomainBuffer.containsKey(segment.rideRoleCode)) {
                buildGraphSegmentStack(segment.rideRoleCode, astronautInDomainBuffer);
            }
        }
        return;
    }

    private void buildGraphSegmentStack(String rideRoleCode, LinkedHashMap<String, Segment> astronautInDomainBuffer) {
        boolean shiftDown = false;
        int bufferIndex = 0;

        for (String roleCode : astronautInDomainBuffer.keySet()) {
            bufferIndex++;
            if (roleCode.equals(rideRoleCode)) {
                shiftDown = true;
            }
            if (shiftDown) {
                AstronautGraphSegment astronautGraphSegment = new AstronautGraphSegment(
                        astronautInDomainBuffer.get(roleCode).ride.segments.getFirst().beginningDate,
                        astronautInDomainBuffer.get(roleCode).ride.segments.getLast().endDate,
                        astronautInDomainBuffer.get(roleCode).ride.segments.getFirst().beginningDate,
                        astronautInDomainBuffer.get(roleCode).ride.segments.getLast().endDate,
                        astronautInDomainBuffer.get(roleCode).ride.astronaut.commonName,
                        astronautInDomainBuffer.get(roleCode).ride.astronaut.citizenship,
                        astronautInDomainBuffer.get(roleCode).ride.mission.name,
                        bufferIndex
                );
                data.add(astronautGraphSegment);
                rangeMaximum = Math.max(rangeMaximum, bufferIndex);
            }
        }
        astronautInDomainBuffer.remove(rideRoleCode);
    }
}
