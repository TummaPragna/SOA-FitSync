package com.fitsync.trainer.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.fitsync.trainer.entity.Trainer;
import com.fitsync.trainer.service.TrainerService;

@RestController
@RequestMapping("/api/trainers")
public class TrainerController {

    private final TrainerService service;

    public TrainerController(TrainerService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Trainer> createTrainer(
            @RequestBody Trainer trainer) {
        return ResponseEntity.ok(
                service.createTrainer(trainer));
    }

    @GetMapping
    public ResponseEntity<List<Trainer>> getAllTrainers() {
        return ResponseEntity.ok(
                service.getAllTrainers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Trainer> getTrainerById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                service.getTrainerById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Trainer> updateTrainer(
            @PathVariable Long id,
            @RequestBody Trainer trainer) {
        return ResponseEntity.ok(
                service.updateTrainer(id, trainer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTrainer(
            @PathVariable Long id) {
        service.deleteTrainer(id);
        return ResponseEntity.ok(
                "Trainer deleted successfully");
    }
}