package com.fitsync.facility.controller;

import com.fitsync.facility.entity.Facility;
import com.fitsync.facility.service.FacilityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/facilities")
public class FacilityController {

    private final FacilityService facilityService;

    public FacilityController(FacilityService facilityService) {
        this.facilityService = facilityService;
    }

    @PostMapping
    public ResponseEntity<Facility> createFacility(
            @RequestBody Facility facility) {

        return ResponseEntity.ok(
                facilityService.createFacility(facility)
        );
    }

    @GetMapping
    public ResponseEntity<List<Facility>> getAllFacilities() {

        return ResponseEntity.ok(
                facilityService.getAllFacilities()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Facility> getFacilityById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                facilityService.getFacilityById(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<Facility> updateFacility(
            @PathVariable Long id,
            @RequestBody Facility facility) {

        return ResponseEntity.ok(
                facilityService.updateFacility(id, facility)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFacility(
            @PathVariable Long id) {

        facilityService.deleteFacility(id);

        return ResponseEntity.ok(
                "Facility deleted successfully"
        );
    }
}