
package com.fitsync.trainer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.fitsync.trainer.dto.TrainerAssignmentRequest;
import com.fitsync.trainer.entity.Trainer;
import com.fitsync.trainer.entity.TrainerAssignment;
import com.fitsync.trainer.repository.TrainerRepository;
import com.fitsync.trainer.repository.TrainerAssignmentRepository;
import com.fitsync.trainer.service.TrainerService;
import com.fitsync.trainer.service.TrainerAssignmentService;

@ExtendWith(MockitoExtension.class)
class TrainerServiceTest {

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TrainerAssignmentRepository assignmentRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private TrainerService trainerService;

    private TrainerAssignmentService assignmentService;

    private Trainer trainer;

    @BeforeEach
    void setUp() {

        trainer = new Trainer();

        trainer.setId(1L);
        trainer.setFullName("Rahul Sharma");
        trainer.setEmail("rahul@gmail.com");
        trainer.setPhone("9876543210");
        trainer.setSpecialization("Weight Training");
        trainer.setExperienceYears(5);
        trainer.setAvailable(true);

        assignmentService = new TrainerAssignmentService(
                assignmentRepository,
                trainerRepository,
                restTemplate
        );

        ReflectionTestUtils.setField(
                assignmentService,
                "memberServiceUrl",
                "http://localhost:8082"
        );
    }

    // 1. Create Trainer
    @Test
    void testCreateTrainer() {

        when(trainerRepository.save(any(Trainer.class)))
                .thenReturn(trainer);

        Trainer result = trainerService.createTrainer(trainer);

        assertNotNull(result);
        assertEquals("Rahul Sharma", result.getFullName());
        assertEquals("rahul@gmail.com", result.getEmail());

        ArgumentCaptor<Trainer> captor =
                ArgumentCaptor.forClass(Trainer.class);

        verify(trainerRepository).save(captor.capture());

        assertNull(captor.getValue().getId());
    }

    // 2. Get All Trainers
    @Test
    void testGetAllTrainers() {

        when(trainerRepository.findAll())
                .thenReturn(Arrays.asList(trainer));

        List<Trainer> result = trainerService.getAllTrainers();

        assertEquals(1, result.size());
        assertEquals("Rahul Sharma", result.get(0).getFullName());

        verify(trainerRepository).findAll();
    }

    // 3. Get Trainer By ID
    @Test
    void testGetTrainerById() {

        when(trainerRepository.findById(1L))
                .thenReturn(Optional.of(trainer));

        Trainer result = trainerService.getTrainerById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());

        verify(trainerRepository).findById(1L);
    }

    // 4. Trainer Not Found
    @Test
    void testTrainerNotFound() {

        when(trainerRepository.findById(100L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> trainerService.getTrainerById(100L)
                );

        assertEquals(404, exception.getStatusCode().value());
    }

    // 5. Update Trainer
    @Test
    void testUpdateTrainer() {

        Trainer updated = new Trainer();

        updated.setFullName("Rahul Updated");
        updated.setEmail("updated@gmail.com");
        updated.setPhone("9999999999");
        updated.setSpecialization("Cardio");
        updated.setExperienceYears(6);
        updated.setAvailable(true);

        when(trainerRepository.findById(1L))
                .thenReturn(Optional.of(trainer));

        when(trainerRepository.save(any(Trainer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Trainer result = trainerService.updateTrainer(1L, updated);

        assertEquals("Rahul Updated", result.getFullName());
        assertEquals("updated@gmail.com", result.getEmail());
        assertEquals("Cardio", result.getSpecialization());
        assertEquals(6, result.getExperienceYears());

        verify(trainerRepository).save(trainer);
    }

    // 6. Delete Trainer
    @Test
    void testDeleteTrainer() {

        when(trainerRepository.findById(1L))
                .thenReturn(Optional.of(trainer));

        trainerService.deleteTrainer(1L);

        verify(trainerRepository).delete(trainer);
    }

    // 7. Successfully Assign Trainer To Member
    @Test
    void testAssignTrainerSuccessfully() {

        TrainerAssignmentRequest request =
                new TrainerAssignmentRequest();

        request.setTrainerId(1L);
        request.setMemberId(10L);

        when(trainerRepository.findById(1L))
                .thenReturn(Optional.of(trainer));

        when(restTemplate.getForEntity(
                "http://localhost:8082/api/members/10",
                Object.class))
                .thenReturn(ResponseEntity.ok(new Object()));

        when(assignmentRepository.existsByMemberIdAndStatus(
                10L, "ACTIVE"))
                .thenReturn(false);

        when(assignmentRepository.save(any(TrainerAssignment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TrainerAssignment result =
                assignmentService.assignTrainer(request);

        assertNotNull(result);
        assertEquals(1L, result.getTrainerId());
        assertEquals(10L, result.getMemberId());
        assertEquals("ACTIVE", result.getStatus());

        verify(assignmentRepository).save(any(TrainerAssignment.class));
    }

    // 8. Assigning Unavailable Trainer
    @Test
    void testAssignUnavailableTrainer() {

        trainer.setAvailable(false);

        TrainerAssignmentRequest request =
                new TrainerAssignmentRequest();

        request.setTrainerId(1L);
        request.setMemberId(10L);

        when(trainerRepository.findById(1L))
                .thenReturn(Optional.of(trainer));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> assignmentService.assignTrainer(request)
                );

        assertEquals(409, exception.getStatusCode().value());

        verifyNoInteractions(restTemplate);

        verify(assignmentRepository, never())
                .save(any(TrainerAssignment.class));
    }

    // 9. Assigning With Non-Existing Trainer
    @Test
    void testAssignWithInvalidTrainer() {

        TrainerAssignmentRequest request =
                new TrainerAssignmentRequest();

        request.setTrainerId(100L);
        request.setMemberId(10L);

        when(trainerRepository.findById(100L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> assignmentService.assignTrainer(request)
                );

        assertEquals(404, exception.getStatusCode().value());

        verifyNoInteractions(restTemplate);
    }

    // 10. Assign Trainer To Invalid Member
    @Test
    void testAssignTrainerToInvalidMember() {

        TrainerAssignmentRequest request =
                new TrainerAssignmentRequest();

        request.setTrainerId(1L);
        request.setMemberId(100L);

        when(trainerRepository.findById(1L))
                .thenReturn(Optional.of(trainer));

        when(restTemplate.getForEntity(
                "http://localhost:8082/api/members/100",
                Object.class))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> assignmentService.assignTrainer(request)
                );

        assertEquals(404, exception.getStatusCode().value());

        verify(assignmentRepository, never())
                .save(any(TrainerAssignment.class));
    }

    // 11. Member Service Returns Server Error
    @Test
    void testMemberServiceError() {

        TrainerAssignmentRequest request =
                new TrainerAssignmentRequest();

        request.setTrainerId(1L);
        request.setMemberId(10L);

        when(trainerRepository.findById(1L))
                .thenReturn(Optional.of(trainer));

        when(restTemplate.getForEntity(
                "http://localhost:8082/api/members/10",
                Object.class))
                .thenThrow(new HttpClientErrorException(
                        HttpStatus.INTERNAL_SERVER_ERROR));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> assignmentService.assignTrainer(request)
                );

        assertEquals(502, exception.getStatusCode().value());
    }

    // 12. Member Service Unavailable
    @Test
    void testMemberServiceUnavailable() {

        TrainerAssignmentRequest request =
                new TrainerAssignmentRequest();

        request.setTrainerId(1L);
        request.setMemberId(10L);

        when(trainerRepository.findById(1L))
                .thenReturn(Optional.of(trainer));

        when(restTemplate.getForEntity(
                "http://localhost:8082/api/members/10",
                Object.class))
                .thenThrow(new ResourceAccessException(
                        "Member Service is unavailable"));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> assignmentService.assignTrainer(request)
                );

        assertEquals(503, exception.getStatusCode().value());
    }

    // 13. Prevent Duplicate Active Assignments
    @Test
    void testDuplicateActiveAssignment() {

        TrainerAssignmentRequest request =
                new TrainerAssignmentRequest();

        request.setTrainerId(1L);
        request.setMemberId(10L);

        when(trainerRepository.findById(1L))
                .thenReturn(Optional.of(trainer));

        when(restTemplate.getForEntity(
                "http://localhost:8082/api/members/10",
                Object.class))
                .thenReturn(ResponseEntity.ok(new Object()));

        when(assignmentRepository.existsByMemberIdAndStatus(
                10L, "ACTIVE"))
                .thenReturn(true);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> assignmentService.assignTrainer(request)
                );

        assertEquals(409, exception.getStatusCode().value());

        verify(assignmentRepository, never())
                .save(any(TrainerAssignment.class));
    }

    // 14. Get All Trainer Assignments
    @Test
    void testGetAllAssignments() {

        TrainerAssignment assignment = new TrainerAssignment();

        assignment.setId(1L);
        assignment.setTrainerId(1L);
        assignment.setMemberId(10L);
        assignment.setStatus("ACTIVE");

        when(assignmentRepository.findAll())
                .thenReturn(Arrays.asList(assignment));

        List<TrainerAssignment> result =
                assignmentService.getAllAssignments();

        assertEquals(1, result.size());
        assertEquals("ACTIVE", result.get(0).getStatus());

        verify(assignmentRepository).findAll();
    }

    // 15. Get Assignments By Member ID
    @Test
    void testGetMemberAssignments() {

        TrainerAssignment assignment = new TrainerAssignment();

        assignment.setMemberId(10L);
        assignment.setTrainerId(1L);

        when(assignmentRepository.findByMemberId(10L))
                .thenReturn(Arrays.asList(assignment));

        List<TrainerAssignment> result =
                assignmentService.getMemberAssignments(10L);

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getMemberId());

        verify(assignmentRepository).findByMemberId(10L);
    }

    // 16. Cancel Trainer Assignment
    @Test
    void testCancelAssignment() {

        TrainerAssignment assignment = new TrainerAssignment();

        assignment.setId(1L);
        assignment.setTrainerId(1L);
        assignment.setMemberId(10L);
        assignment.setStatus("ACTIVE");

        when(assignmentRepository.findById(1L))
                .thenReturn(Optional.of(assignment));

        when(assignmentRepository.save(any(TrainerAssignment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TrainerAssignment result =
                assignmentService.cancelAssignment(1L);

        assertEquals("CANCELLED", result.getStatus());

        verify(assignmentRepository).save(assignment);
    }

    // 17. Cancel Non-Existing Assignment
    @Test
    void testCancelNonExistingAssignment() {

        when(assignmentRepository.findById(100L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> assignmentService.cancelAssignment(100L)
                );

        assertEquals(404, exception.getStatusCode().value());
    }
}
