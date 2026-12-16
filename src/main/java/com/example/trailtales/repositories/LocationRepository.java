package com.example.trailtales.repositories;

import com.example.trailtales.models.Location;

import java.util.List;
import java.util.Optional;

public interface LocationRepository {

    List<Location> findAll();

    Optional<Location> findById(Integer id);

    Location save(Location location);

    void delete(Location location);

    boolean hasRelatedRecords(Integer id);
}