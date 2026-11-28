package com.fitsync.trainer.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.fitsync.trainer.dto.TrainerAssignmentRequest;
import com.fitsync.trainer.entity.TrainerAssignment;
import com.fitsync.trainer.service.TrainerAssignmentService;

@RestController
@RequestMapping("/api/trainer-assignments")
public class TrainerAssignmentController {

    private final TrainerAssignmentService service;

    public TrainerAssignmentController(
            TrainerAssignmentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TrainerAssignment> assignTrainer(
            @RequestBody TrainerAssignmentRequest request) {
        return ResponseEntity.ok(
                service.assignTrainer(request));
    }

    @GetMapping
    public ResponseEntity<List<TrainerAssignment>>
            getAllAssignments() {
        return ResponseEntity.ok(
                service.getAllAssignments());
    }

    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<TrainerAssignment>>
            getMemberAssignments(
                    @PathVariable Long memberId) {
        return ResponseEntity.ok(
                service.getMemberAssignments(memberId));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<TrainerAssignment> cancelAssignment(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                service.cancelAssignment(id));
    }
}