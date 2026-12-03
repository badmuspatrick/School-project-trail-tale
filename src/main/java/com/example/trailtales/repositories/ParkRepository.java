package com.example.trailtales.repositories;

import com.example.trailtales.models.Park;

import java.util.List;
import java.util.Optional;

public interface ParkRepository {

    List<Park> findAll();

    Optional<Park> findById(Integer id);

    Park save(Park park);

    void delete(Park park);
}