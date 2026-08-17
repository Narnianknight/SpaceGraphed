package com.spacegraphed.spacegraphed.controller;

import com.spacegraphed.spacegraphed.data.Data;
import com.spacegraphed.spacegraphed.resource.CountryCodes;
import com.spacegraphed.spacegraphed.resource.graph.AstronautGraph;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Controller {

    @RequestMapping(value = "astronauts/{*station}", produces = "application/json")
    public AstronautGraph astronautGraph(@PathVariable String station) {
        if (station.isEmpty()) {
            return new AstronautGraph(Data.missions);
        }
        station = station.replace("/", "");
        return new AstronautGraph(Data.missions, Data.getGcatStationName(station));
    }

    @RequestMapping(value = "country-codes", produces = "application/json")
    public CountryCodes countries() {
        return new CountryCodes(Data.countries);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handle() {
        return ResponseEntity.notFound().build();
    }
}
