package com.example.trailtales.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "waymarkers")
@Getter
@Setter
@NoArgsConstructor
public class Waymarker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
    private String description;
    private String accessCode;
    private Double longitude;
    private Double latitude;
    private String imagePath;
    private int trailOrder;
}
