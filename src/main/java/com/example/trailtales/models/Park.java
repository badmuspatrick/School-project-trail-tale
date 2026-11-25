package com.example.trailtales.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "parks")
@Getter
@Setter
@NoArgsConstructor
public class Park {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Integer id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 150)
    private String location;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_path", length = 255)
    private String imagePath;

    private Double latitude;

    private Double longitude;
}