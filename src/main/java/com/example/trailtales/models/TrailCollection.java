package com.example.trailtales.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

// A collection to act as a bridge between all of the data in the user table, waymarker table, and trails table, and
// allow collected waymarkers on a trail by a user be displayed on the app.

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