package com.example.pokedex.service;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;

import com.example.pokedex.exception.ResourceNotFoundException;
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

    public Trainer findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Treinador nao encontrado: id " + id));
    }

    public Trainer create(Trainer trainer) {
        if (trainer.getId() == null) {
            trainer.setId(nextId());
        }
        return repository.save(trainer);
    }

    public Trainer update(Integer id, Trainer data) {
        Trainer existing = findById(id);
        existing.setName(data.getName());
        existing.setBadges(data.getBadges());
        existing.setPokemonIds(data.getPokemonIds());
        return repository.save(existing);
    }

    public void delete(Integer id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Treinador nao encontrado: id " + id);
        }
        repository.deleteById(id);
    }

    private Integer nextId() {
        return repository.findAll().stream()
                .map(Trainer::getId)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(0) + 1;
    }
}
