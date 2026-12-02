package com.example.trailtales.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class TrailCollection {

    private Integer id;

    private String name;
    private Integer collectedCount;
    private Integer totalCount;
    private List<Waymarker> collectedWaymarkers;
}