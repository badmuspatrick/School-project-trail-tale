package com.example.trailtales.repositories;

import com.example.trailtales.models.Waymarker;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WaymarkerRepository extends JpaRepository<Waymarker, Integer> {

    Optional<Waymarker> findByAccessCode(String code);
}
