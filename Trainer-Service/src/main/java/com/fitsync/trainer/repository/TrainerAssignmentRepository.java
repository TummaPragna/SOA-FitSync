package com.fitsync.trainer.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.fitsync.trainer.entity.TrainerAssignment;

public interface TrainerAssignmentRepository
        extends JpaRepository<TrainerAssignment, Long> {

    List<TrainerAssignment> findByMemberId(Long memberId);

    boolean existsByMemberIdAndStatus(
            Long memberId, String status);
}