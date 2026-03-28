package com.lve.lve.Services;

import com.lve.lve.Models.Compte;
import com.lve.lve.Repository.CompteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CompteService {

    @Autowired
    private CompteRepository compteRepository;

    public List<Compte> getAll() {
        return compteRepository.findAll();
    }

    public Optional<Compte> getById(Integer id) {
        return compteRepository.findById(id);
    }

    public Optional<Compte> getByEmail(String email) {
        return compteRepository.findByEmail(email);
    }

    public Compte save(Compte compte) {
        return compteRepository.save(compte);
    }

    public void delete(Integer id) {
        compteRepository.deleteById(id);
    }
}
