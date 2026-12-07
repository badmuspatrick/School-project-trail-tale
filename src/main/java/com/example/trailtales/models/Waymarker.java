package com.example.trailtales.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Waymarker {

    private Integer id;

    private String name;
    private String description;
    private String adultDescription;
    private String accessCode;
    private Double longitude;
    private Double latitude;
    private String imagePath;
    private int trailOrder;
}
