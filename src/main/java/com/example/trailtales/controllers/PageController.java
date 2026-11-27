package com.example.trailtales.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;

@Controller
public class PageController {

    @GetMapping("/index")
    public String index() {
        return "index";
    }

    @GetMapping("/account")
    public String account() {
        return "account";
    }

    @GetMapping("/discover")
    public String discover() {
        return "discover";
    }

    @GetMapping("/leaderboard")
    public String leaderboard() {
        return "leaderboard";
    }

    @GetMapping("/myTrails")
    public String myTrails() {
        return "myTrails";
    }

    @GetMapping("/browsetrails")
    public String browsetrails() {return "browsetrails";}

    @GetMapping("/trail-details")
    public String showTrailDetails() {return "trail-details";}

    @GetMapping("/trail-map")
    public String showTrailMap() {return "trail-map";}
}
