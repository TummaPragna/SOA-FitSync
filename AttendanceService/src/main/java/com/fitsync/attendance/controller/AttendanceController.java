package com.fitsync.attendance.controller;

import com.fitsync.attendance.entity.Attendance;
import com.fitsync.attendance.repository.AttendanceRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceRepository repository;

    public AttendanceController(AttendanceRepository repository) {
        this.repository = repository;
    }

    @PostMapping("/check-in")
    public Attendance checkIn(@RequestBody Attendance attendance) {

        attendance.setCheckIn(LocalDateTime.now());
        attendance.setStatus("CHECKED_IN");

        return repository.save(attendance);
    }

    @PutMapping("/{id}/check-out")
    public Attendance checkOut(@PathVariable Long id) {

        Attendance attendance = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attendance record not found"));

        attendance.setCheckOut(LocalDateTime.now());
        attendance.setStatus("CHECKED_OUT");

        return repository.save(attendance);
    }

    @GetMapping
    public List<Attendance> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Attendance getById(@PathVariable Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attendance record not found"));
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
    public String delete(@PathVariable Long id) {

        repository.deleteById(id);

        return "Attendance record deleted successfully";
    }
}