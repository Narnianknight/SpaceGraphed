package com.spacegraphed.spacegraphed.controller;

import com.spacegraphed.spacegraphed.cache.JsonCache;
import com.spacegraphed.spacegraphed.data.Data;
import com.spacegraphed.spacegraphed.resource.graph.AstronautGraph;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.core.type.TypeReference;

import java.util.Map;

@RestController
@RequestMapping(produces = "application/json")
public class Controller {

    @GetMapping("astronauts/{*station}")
    public AstronautGraph astronautGraph(@PathVariable String station) {
        if (station.isEmpty()) {
            return JsonCache.get("resource/graph/astronauts.json",
                    new TypeReference<AstronautGraph>() {},
                    () -> new AstronautGraph(Data.missions)
            );
        }

        return JsonCache.get(String.format("resource/graph/astronauts%s.json", station),
                new TypeReference<AstronautGraph>() {},
                () -> new AstronautGraph(Data.missions, Data.getGcatStationName(station.replace("/", "")))
        );
    }

    @GetMapping("country-codes")
    public Map<String, String> countryCodes() {
        return Data.countryCodes;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handle() {
        return ResponseEntity.notFound().build();
    }
}
