
package com.fitsync.attendance.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.fitsync.attendance.entity.Attendance;
import com.fitsync.attendance.repository.AttendanceRepository;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceRepository repository;
    private final RestTemplate restTemplate;

    public AttendanceController(
            AttendanceRepository repository,
            RestTemplate restTemplate) {
        this.repository = repository;
        this.restTemplate = restTemplate;
    }

    @PostMapping("/check-in")
    public Attendance checkIn(@RequestBody Attendance attendance) {

        Map member;

        // Verify member through Member Service
        try {
            member = restTemplate.getForObject(
                "http://MEMBER-SERVICE/api/members/{id}",
                Map.class,
                attendance.getMemberId()
            );

        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Member not found");
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Member Service is unavailable");
        }

        if (member == null || member.get("userId") == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Member not found");
        }

        Long userId = ((Number) member.get("userId")).longValue();

        // Verify active membership through Subscription Service
        Boolean valid;

        try {
            valid = restTemplate.getForObject(
                "http://SUBSCRIPTION-SERVICE/api/memberships/validate/{userId}",
                Boolean.class,
                userId
            );

        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Subscription Service is unavailable");
        }

        if (!Boolean.TRUE.equals(valid)) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Check-in denied: No active membership found");
        }

        // Prevent duplicate check-in
        boolean alreadyCheckedIn = repository
            .findByMemberId(attendance.getMemberId())
            .stream()
            .anyMatch(a -> "CHECKED_IN".equalsIgnoreCase(a.getStatus()));

        if (alreadyCheckedIn) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Member is already checked in");
        }

        attendance.setCheckIn(LocalDateTime.now());
        attendance.setCheckOut(null);
        attendance.setStatus("CHECKED_IN");

        return repository.save(attendance);
    }

    @PutMapping("/{id}/check-out")
    public Attendance checkOut(@PathVariable Long id) {

        Attendance attendance = repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Attendance record not found"));

        if (!"CHECKED_IN".equalsIgnoreCase(attendance.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Member has not checked in");
        }

        attendance.setCheckOut(LocalDateTime.now());
        attendance.setStatus("CHECKED_OUT");

        return repository.save(attendance);
    }

    @GetMapping
    public List<Attendance> getAllAttendance() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Attendance getAttendanceById(@PathVariable Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Attendance record not found"));
    }

    @GetMapping("/member/{memberId}")
    public List<Attendance> getByMember(@PathVariable Long memberId) {
        return repository.findByMemberId(memberId);
    }

    @GetMapping("/facility/{facilityId}")
    public List<Attendance> getByFacility(@PathVariable Long facilityId) {
        return repository.findByFacilityId(facilityId);
    }

    @GetMapping("/status/{status}")
    public List<Attendance> getByStatus(@PathVariable String status) {
        return repository.findByStatus(status);
    }

    @DeleteMapping("/{id}")
    public String deleteAttendance(@PathVariable Long id) {

        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Attendance record not found");
        }

        repository.deleteById(id);
        return "Attendance record deleted successfully";
    }
}
