package com.fitsync.attendance.repository;

import com.fitsync.attendance.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByMemberId(Long memberId);

    List<Attendance> findByFacilityId(Long facilityId);

    List<Attendance> findByStatus(String status);
}