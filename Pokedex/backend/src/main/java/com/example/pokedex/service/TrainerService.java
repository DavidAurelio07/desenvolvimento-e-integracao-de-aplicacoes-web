package com.example.pokedex.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.pokedex.model.Trainer;
import com.example.pokedex.repository.TrainerRepository;

@Service
public class TrainerService {

    private final TrainerRepository repository;

    public TrainerService(TrainerRepository repository) {
        this.repository = repository;
    }

    public List<Trainer> findAll() {
        return repository.findAll();
    }

    public Optional<Trainer> findById(Integer id) {
        return repository.findById(id);
    }

    public Trainer create(Trainer trainer) {
        if (trainer.getId() == null) {
            trainer.setId(nextId());
        }
        return repository.save(trainer);
    }

    public Optional<Trainer> update(Integer id, Trainer data) {
        return repository.findById(id).map(existing -> {
            existing.setName(data.getName());
            existing.setBadges(data.getBadges());
            existing.setPokemonIds(data.getPokemonIds());
            return repository.save(existing);
        });
    }

    public boolean delete(Integer id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }

    private Integer nextId() {
        return repository.findAll().stream()
                .map(Trainer::getId)
                .filter(java.util.Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(0) + 1;
    }
}
