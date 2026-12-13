package com.example.trailtales.models;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Location {

    @Setter(AccessLevel.NONE)
    private Integer id;

    private String name;

    private String location;

    private String description;

    private String imagePath;

    private Double latitude;

    private Double longitude;
}