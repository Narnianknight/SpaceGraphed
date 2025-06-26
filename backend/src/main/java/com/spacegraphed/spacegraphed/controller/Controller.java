package com.spacegraphed.spacegraphed.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Controller {

    @GetMapping("")
    public String hello() {
        return "Test";
    }
}
