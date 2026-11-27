package com.example.pokedex.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.pokedex.model.Trainer;

public interface TrainerRepository extends MongoRepository<Trainer, Integer> {
}
