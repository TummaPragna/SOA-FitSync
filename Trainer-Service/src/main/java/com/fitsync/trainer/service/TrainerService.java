package com.fitsync.trainer.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fitsync.trainer.entity.Trainer;
import com.fitsync.trainer.repository.TrainerRepository;

@Service
public class TrainerService {

    private final TrainerRepository repository;

    public TrainerService(TrainerRepository repository) {
        this.repository = repository;
    }

    public Trainer createTrainer(Trainer trainer) {
        trainer.setId(null);
        return repository.save(trainer);
    }

    public List<Trainer> getAllTrainers() {
        return repository.findAll();
    }

    public Trainer getTrainerById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Trainer not found"));
    }

    public Trainer updateTrainer(Long id, Trainer updated) {
        Trainer trainer = getTrainerById(id);

        trainer.setFullName(updated.getFullName());
        trainer.setEmail(updated.getEmail());
        trainer.setPhone(updated.getPhone());
        trainer.setSpecialization(
                updated.getSpecialization());
        trainer.setExperienceYears(
                updated.getExperienceYears());
        trainer.setAvailable(updated.isAvailable());

        return repository.save(trainer);
    }

    public void deleteTrainer(Long id) {
        Trainer trainer = getTrainerById(id);
        repository.delete(trainer);
    }
}