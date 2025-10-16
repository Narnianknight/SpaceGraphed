package com.spacegraphed.spacegraphed.controller;

import com.spacegraphed.spacegraphed.SpaceGraphedApplication;
import com.spacegraphed.spacegraphed.graph.AstronautGraph;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/astronauts")
public class Controller {

    @GetMapping(value = "/iss", produces = "application/json")
    public AstronautGraph astronautGraph() {
        return SpaceGraphedApplication.ag;
    }
}
