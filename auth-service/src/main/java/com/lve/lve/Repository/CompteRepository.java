package com.lve.lve.Repository;

import com.lve.lve.Models.Compte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CompteRepository extends JpaRepository<Compte, Integer> {
    Optional<Compte> findByEmail(String email);
    Boolean existsByEmail(String email);
}
