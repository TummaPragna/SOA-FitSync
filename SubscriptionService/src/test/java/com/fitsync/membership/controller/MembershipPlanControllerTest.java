package com.fitsync.membership.controller;

import com.fitsync.membership.entity.MembershipPlan;
import com.fitsync.membership.repository.MembershipPlanRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MembershipPlanControllerTest {

    @Mock
    private MembershipPlanRepository repository;

    @InjectMocks
    private MembershipPlanController controller;

    private MembershipPlan plan;

    @BeforeEach
    void setUp() {
        plan = new MembershipPlan();
        plan.setId(1L);
        plan.setName("Premium");
        plan.setDescription("Full gym access");
        plan.setDurationMonths(3);
        plan.setPrice(3000.0);
        plan.setAccessType("ALL_FACILITIES");
        plan.setStatus("ACTIVE");
    }

    @Test
    void createPlanSuccess() {
        when(repository.save(plan)).thenReturn(plan);

        MembershipPlan result = controller.create(plan);

        assertNotNull(result);
        assertEquals("Premium", result.getName());
        verify(repository).save(plan);
    }

    @Test
    void getAllPlansSuccess() {
        when(repository.findAll()).thenReturn(List.of(plan));

        List<MembershipPlan> result = controller.getAll();

        assertEquals(1, result.size());
        assertEquals("Premium", result.get(0).getName());
    }

    @Test
    void getPlanByIdSuccess() {
        when(repository.findById(1L)).thenReturn(Optional.of(plan));

        MembershipPlan result = controller.getById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getPlanByIdNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> controller.getById(999L)
        );

        assertEquals("Plan not found", exception.getMessage());
    }

    @Test
    void updatePlanSuccess() {
        when(repository.findById(1L)).thenReturn(Optional.of(plan));
        when(repository.save(any(MembershipPlan.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MembershipPlan updated = new MembershipPlan();
        updated.setName("Gold");
        updated.setDescription("Updated gym access");
        updated.setDurationMonths(6);
        updated.setPrice(5000.0);
        updated.setAccessType("ALL_FACILITIES");
        updated.setStatus("ACTIVE");

        MembershipPlan result = controller.update(1L, updated);

        assertEquals("Gold", result.getName());
        assertEquals("Updated gym access", result.getDescription());
        assertEquals(6, result.getDurationMonths());
        assertEquals(5000.0, result.getPrice());

        verify(repository).save(plan);
    }

    @Test
    void updatePlanNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        MembershipPlan updated = new MembershipPlan();

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> controller.update(999L, updated)
        );

        assertEquals("Plan not found", exception.getMessage());
        verify(repository, never()).save(any(MembershipPlan.class));
    }

    @Test
    void deletePlanSuccess() {
        doNothing().when(repository).deleteById(1L);

        String result = controller.delete(1L);

        assertEquals("Membership plan deleted successfully", result);
        verify(repository).deleteById(1L);
    }
}