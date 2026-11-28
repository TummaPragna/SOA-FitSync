package com.fitsync.membership.controller;

import com.fitsync.membership.entity.MembershipPlan;
import com.fitsync.membership.repository.MembershipPlanRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/membership-plans")
public class MembershipPlanController {

    private final MembershipPlanRepository repository;

    public MembershipPlanController(MembershipPlanRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public MembershipPlan create(@RequestBody MembershipPlan plan) {
        return repository.save(plan);
    }

    @GetMapping
    public List<MembershipPlan> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public MembershipPlan getById(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plan not found"));
    }

    @PutMapping("/{id}")
    public MembershipPlan update(
            @PathVariable Long id,
            @RequestBody MembershipPlan updated) {

        MembershipPlan plan = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plan not found"));

        plan.setName(updated.getName());
        plan.setDescription(updated.getDescription());
        plan.setDurationMonths(updated.getDurationMonths());
        plan.setPrice(updated.getPrice());
        plan.setAccessType(updated.getAccessType());
        plan.setStatus(updated.getStatus());

        return repository.save(plan);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {

        repository.deleteById(id);

        return "Membership plan deleted successfully";
    }
}