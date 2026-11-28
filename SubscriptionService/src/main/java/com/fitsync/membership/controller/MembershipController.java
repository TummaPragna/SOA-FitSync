
package com.fitsync.membership.controller;

import com.fitsync.membership.entity.Membership;
import com.fitsync.membership.repository.MembershipRepository;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/memberships")
public class MembershipController {

    private final MembershipRepository repository;

    public MembershipController(MembershipRepository repository) {
        this.repository = repository;
    }

    // Create Membership
    @PostMapping
    public Membership create(@RequestBody Membership membership) {

        if (membership.getStartDate() == null) {
            membership.setStartDate(LocalDate.now());
        }

        if (membership.getStatus() == null) {
            membership.setStatus("ACTIVE");
        }

        return repository.save(membership);
    }

    // Get All Memberships
    @GetMapping
    public List<Membership> getAll() {
        return repository.findAll();
    }

    // Get Membership By ID
    @GetMapping("/{id}")
    public Membership getById(@PathVariable Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Membership not found"));
    }

    // Get Memberships By User ID
    @GetMapping("/user/{userId}")
    public List<Membership> getByUser(@PathVariable Long userId) {
        return repository.findByUserId(userId);
    }

    // Get Memberships By Status
    @GetMapping("/status/{status}")
    public List<Membership> getByStatus(@PathVariable String status) {
        return repository.findByStatus(status);
    }

    // Validate Membership Before Attendance Check-in
    @GetMapping("/validate/{userId}")
    public boolean validateMembership(@PathVariable Long userId) {

        List<Membership> memberships =
                repository.findByUserId(userId);

        return memberships.stream().anyMatch(membership ->

            "ACTIVE".equalsIgnoreCase(membership.getStatus())

            && membership.getEndDate() != null

            && !membership.getEndDate().isBefore(LocalDate.now())
        );
    }

    // Update Membership
    @PutMapping("/{id}")
    public Membership update(
            @PathVariable Long id,
            @RequestBody Membership updated) {

        Membership membership = repository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Membership not found"));

        membership.setUserId(updated.getUserId());
        membership.setPlanId(updated.getPlanId());
        membership.setStartDate(updated.getStartDate());
        membership.setEndDate(updated.getEndDate());
        membership.setStatus(updated.getStatus());

        return repository.save(membership);
    }

    // Delete Membership
    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {

        repository.deleteById(id);

        return "Membership deleted successfully";
    }
}
