package com.fitsync.facility.service;

import com.fitsync.facility.entity.Facility;
import com.fitsync.facility.repository.FacilityRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FacilityService {

    private final FacilityRepository facilityRepository;

    public FacilityService(FacilityRepository facilityRepository) {
        this.facilityRepository = facilityRepository;
    }

    public Facility createFacility(Facility facility) {
        return facilityRepository.save(facility);
    }

    public List<Facility> getAllFacilities() {
        return facilityRepository.findAll();
    }

    public Facility getFacilityById(Long id) {
        return facilityRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Facility not found"));
    }

    public Facility updateFacility(Long id, Facility updated) {

        Facility facility = getFacilityById(id);

        facility.setName(updated.getName());
        facility.setType(updated.getType());
        facility.setLocation(updated.getLocation());
        facility.setDescription(updated.getDescription());
        facility.setCapacity(updated.getCapacity());
        facility.setStatus(updated.getStatus());

        return facilityRepository.save(facility);
    }

    public void deleteFacility(Long id) {
        facilityRepository.deleteById(id);
    }
}