package com.fitsync.membership.controller;

import com.fitsync.membership.entity.Membership;
import com.fitsync.membership.repository.MembershipRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MembershipControllerTest {

    @Mock
    private MembershipRepository repository;

    @InjectMocks
    private MembershipController controller;

    private Membership membership;

    @BeforeEach
    void setUp() {
        membership = new Membership();
        membership.setId(1L);
        membership.setUserId(1L);
        membership.setPlanId(1L);
        membership.setStartDate(LocalDate.now());
        membership.setEndDate(LocalDate.now().plusMonths(1));
        membership.setStatus("ACTIVE");
    }

    @Test
    void createMembershipSuccess() {
        when(repository.save(any(Membership.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Membership result = controller.create(membership);

        assertNotNull(result);
        assertEquals(1L, result.getUserId());
        assertEquals("ACTIVE", result.getStatus());

        verify(repository).save(membership);
    }

    @Test
    void createMembershipWithDefaultValues() {
        Membership newMembership = new Membership();
        newMembership.setUserId(2L);
        newMembership.setPlanId(1L);

        when(repository.save(any(Membership.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Membership result = controller.create(newMembership);

        assertEquals(LocalDate.now(), result.getStartDate());
        assertEquals("ACTIVE", result.getStatus());
    }

    @Test
    void getAllMembershipsSuccess() {
        when(repository.findAll())
                .thenReturn(List.of(membership));

        List<Membership> result = controller.getAll();

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getUserId());
    }

    @Test
    void getMembershipByIdSuccess() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(membership));

        Membership result = controller.getById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getMembershipByIdNotFound() {
        when(repository.findById(999L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> controller.getById(999L)
        );

        assertEquals("Membership not found", exception.getMessage());
    }

    @Test
    void getMembershipsByUserSuccess() {
        when(repository.findByUserId(1L))
                .thenReturn(List.of(membership));

        List<Membership> result = controller.getByUser(1L);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getUserId());
    }

    @Test
    void getMembershipsByStatusSuccess() {
        when(repository.findByStatus("ACTIVE"))
                .thenReturn(List.of(membership));

        List<Membership> result = controller.getByStatus("ACTIVE");

        assertEquals(1, result.size());
        assertEquals("ACTIVE", result.get(0).getStatus());
    }

    @Test
    void validateMembershipSuccess() {
        when(repository.findByUserId(1L))
                .thenReturn(List.of(membership));

        boolean result = controller.validateMembership(1L);

        assertTrue(result);
    }

    @Test
    void validateMembershipExpired() {
        membership.setEndDate(LocalDate.now().minusDays(1));

        when(repository.findByUserId(1L))
                .thenReturn(List.of(membership));

        boolean result = controller.validateMembership(1L);

        assertFalse(result);
    }

    @Test
    void validateMembershipInactive() {
        membership.setStatus("EXPIRED");

        when(repository.findByUserId(1L))
                .thenReturn(List.of(membership));

        boolean result = controller.validateMembership(1L);

        assertFalse(result);
    }

    @Test
    void updateMembershipSuccess() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(membership));

        when(repository.save(any(Membership.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Membership updated = new Membership();
        updated.setUserId(2L);
        updated.setPlanId(2L);
        updated.setStartDate(LocalDate.now());
        updated.setEndDate(LocalDate.now().plusMonths(3));
        updated.setStatus("ACTIVE");

        Membership result = controller.update(1L, updated);

        assertEquals(2L, result.getUserId());
        assertEquals(2L, result.getPlanId());
        assertEquals(LocalDate.now().plusMonths(3), result.getEndDate());

        verify(repository).save(membership);
    }
    @Test
    void deleteMembershipSuccess() {
        doNothing().when(repository).deleteById(1L);

        String result = controller.delete(1L);

        assertEquals("Membership deleted successfully", result);

        verify(repository).deleteById(1L);
    }
}