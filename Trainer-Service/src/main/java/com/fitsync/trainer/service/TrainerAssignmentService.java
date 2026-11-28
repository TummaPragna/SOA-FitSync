package com.fitsync.trainer.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.fitsync.trainer.dto.TrainerAssignmentRequest;
import com.fitsync.trainer.entity.Trainer;
import com.fitsync.trainer.entity.TrainerAssignment;
import com.fitsync.trainer.repository.TrainerAssignmentRepository;
import com.fitsync.trainer.repository.TrainerRepository;

@Service
public class TrainerAssignmentService {

    private final TrainerAssignmentRepository assignmentRepository;
    private final TrainerRepository trainerRepository;
    private final RestTemplate restTemplate;

    @Value("${member.service.url}")
    private String memberServiceUrl;

    public TrainerAssignmentService(
            TrainerAssignmentRepository assignmentRepository,
            TrainerRepository trainerRepository,
            RestTemplate restTemplate) {

        this.assignmentRepository = assignmentRepository;
        this.trainerRepository = trainerRepository;
        this.restTemplate = restTemplate;
    }

    public TrainerAssignment assignTrainer(
            TrainerAssignmentRequest request) {

        Trainer trainer = trainerRepository
                .findById(request.getTrainerId())
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Trainer not found"));

        if (!trainer.isAvailable()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Trainer is not available");
        }

        if (!memberExists(request.getMemberId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Member not found");
        }

        if (assignmentRepository
                .existsByMemberIdAndStatus(
                        request.getMemberId(), "ACTIVE")) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Member already has an active trainer");
        }

        TrainerAssignment assignment =
                new TrainerAssignment();

        assignment.setTrainerId(trainer.getId());
        assignment.setMemberId(request.getMemberId());
        assignment.setStatus("ACTIVE");

        return assignmentRepository.save(assignment);
    }

    private boolean memberExists(Long memberId) {

        try {
            restTemplate.getForEntity(
                    memberServiceUrl + "/api/members/" + memberId,
                    Object.class);

            return true;

        } catch (HttpStatusCodeException e) {

            if (e.getStatusCode().value() == 404) {
                return false;
            }

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Member Service returned an error");

        } catch (ResourceAccessException e) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Member Service is unavailable");
        }
    }

    public List<TrainerAssignment> getAllAssignments() {
        return assignmentRepository.findAll();
    }

    public List<TrainerAssignment> getMemberAssignments(
            Long memberId) {
        return assignmentRepository.findByMemberId(memberId);
    }

    public TrainerAssignment cancelAssignment(Long id) {

        TrainerAssignment assignment =
                assignmentRepository.findById(id)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Assignment not found"));

        assignment.setStatus("CANCELLED");

        return assignmentRepository.save(assignment);
    }
}