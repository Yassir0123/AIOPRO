package com.lve.lve.Controllers;

import com.lve.lve.Models.Compte;
import com.lve.lve.Services.CompteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/comptes")
@CrossOrigin(origins = "*")
public class CompteController {

    private final CompteService compteService;
    private final PasswordEncoder passwordEncoder;

    public CompteController(CompteService compteService, PasswordEncoder passwordEncoder) {
        this.compteService = compteService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public List<Compte> getAllComptes() {
        return compteService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Compte> getCompteById(@PathVariable Integer id) {
        Optional<Compte> compte = compteService.getById(id);
        return compte.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public Compte createCompte(@RequestBody Compte compte) {
        if (compte.getPassword() == null || compte.getPassword().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required");
        }
        if (compte.getEmail() == null || compte.getEmail().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required");
        }
        
        Optional<Compte> existingCompte = compteService.getByEmail(compte.getEmail());
        if (existingCompte.isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is already taken");
        }

        compte.setPassword(passwordEncoder.encode(compte.getPassword()));
        return compteService.save(compte);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Compte> updateCompte(@PathVariable Integer id, @RequestBody Compte compteDetails) {
        Optional<Compte> optionalCompte = compteService.getById(id);
        if (optionalCompte.isPresent()) {
            Compte existingCompte = optionalCompte.get();
            if (compteDetails.getEmail() != null && !compteDetails.getEmail().isEmpty()) {
                existingCompte.setEmail(compteDetails.getEmail());
            }
            if (compteDetails.getPassword() != null && !compteDetails.getPassword().isEmpty()) {
                existingCompte.setPassword(passwordEncoder.encode(compteDetails.getPassword()));
            }
            return ResponseEntity.ok(compteService.save(existingCompte));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCompte(@PathVariable Integer id) {
        Optional<Compte> optionalCompte = compteService.getById(id);
        if (optionalCompte.isPresent()) {
            compteService.delete(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
