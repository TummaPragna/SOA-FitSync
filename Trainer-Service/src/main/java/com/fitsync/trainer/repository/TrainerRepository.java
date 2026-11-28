package com.fitsync.trainer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.fitsync.trainer.entity.Trainer;

public interface TrainerRepository
        extends JpaRepository<Trainer, Long> {
}