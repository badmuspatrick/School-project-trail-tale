package com.example.trailtales.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/index")
    public String index() {
        return "index";
    }

    @GetMapping("/discover")
    public String discover() {
        return "maintenance";
    }

    @GetMapping("/leaderboard")
    public String leaderboard() {
        return "maintenance";
    }

    @GetMapping("/myTrails")
    public String myTrails() {
        return "maintenance";
    }

    @GetMapping("/browsetrails")
    public String browsetrails() {return "browsetrails";}

    @GetMapping("/trail-details")
    public String showTrailDetails() {return "trail-details";}

    @GetMapping("/trail-map")
    public String showTrailMap() {return "trail-map";}
}
