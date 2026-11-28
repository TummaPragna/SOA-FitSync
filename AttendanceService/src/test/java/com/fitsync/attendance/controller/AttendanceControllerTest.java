
package com.fitsync.attendance.controller;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.fitsync.attendance.entity.Attendance;
import com.fitsync.attendance.repository.AttendanceRepository;

@ExtendWith(MockitoExtension.class)
class AttendanceControllerTest {

    @Mock
    private AttendanceRepository repository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private AttendanceController controller;

    private Attendance attendance;

    @BeforeEach
    void setUp() {
        attendance = new Attendance();
        attendance.setId(1L);
        attendance.setMemberId(1L);
        attendance.setFacilityId(1L);
        attendance.setStatus("CHECKED_IN");

        controller = new AttendanceController(
            repository,
            restTemplate
        );
    }
    @Test
    void getAttendanceByIdSuccess() {

        when(repository.findById(1L))
                .thenReturn(Optional.of(attendance));

        Attendance result = controller.getAttendanceById(1L);

        assertEquals(1L, result.getId());
        assertEquals("CHECKED_IN", result.getStatus());
    }

    @Test
    void getAttendanceByIdNotFound() {

        when(repository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> controller.getAttendanceById(999L)
        );
    }

    @Test
    void checkOutSuccess() {

        when(repository.findById(1L))
                .thenReturn(Optional.of(attendance));

        when(repository.save(any(Attendance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Attendance result = controller.checkOut(1L);

        assertNotNull(result);
        assertNotNull(result.getCheckOut());
        assertEquals("CHECKED_OUT", result.getStatus());

        verify(repository).save(attendance);
    }
    @Test
    void checkOutWhenNotCheckedIn() {

        attendance.setStatus("CHECKED_OUT");

        when(repository.findById(1L))
                .thenReturn(Optional.of(attendance));

        assertThrows(
                ResponseStatusException.class,
                () -> controller.checkOut(1L)
        );

        verify(repository, never()).save(any());
    }

    @Test
    void deleteAttendanceSuccess() {

        when(repository.existsById(1L)).thenReturn(true);

        String result = controller.deleteAttendance(1L);

        assertEquals(
                "Attendance record deleted successfully",
                result
        );

        verify(repository).deleteById(1L);
    }

    @Test
    void deleteAttendanceNotFound() {

        when(repository.existsById(999L)).thenReturn(false);

        assertThrows(
                ResponseStatusException.class,
                () -> controller.deleteAttendance(999L)
        );

        verify(repository, never()).deleteById(anyLong());
    }

@Test
void checkInWithoutActiveMembership() {

    Map<String, Object> member = new HashMap<>();
    member.put("userId", 999L);

    when(restTemplate.getForObject(
        "http://MEMBER-SERVICE/api/members/{id}",
        Map.class, 1L
    )).thenReturn(member);

    when(restTemplate.getForObject(
        "http://SUBSCRIPTION-SERVICE/api/memberships/validate/{userId}",
        Boolean.class, 999L
    )).thenReturn(false);

    ResponseStatusException exception = assertThrows(
        ResponseStatusException.class,
        () -> controller.checkIn(attendance)
    );

    assertEquals(403, exception.getStatusCode().value());
    verify(repository, never()).save(any());
}

@Test
void checkInWhenAlreadyCheckedIn() {

    Map<String, Object> member = new HashMap<>();
    member.put("userId", 1L);

    when(restTemplate.getForObject(
        "http://MEMBER-SERVICE/api/members/{id}",
        Map.class, 1L
    )).thenReturn(member);

    when(restTemplate.getForObject(
        "http://SUBSCRIPTION-SERVICE/api/memberships/validate/{userId}",
        Boolean.class, 1L
    )).thenReturn(true);

    when(repository.findByMemberId(1L))
        .thenReturn(List.of(attendance));

    ResponseStatusException exception = assertThrows(
        ResponseStatusException.class,
        () -> controller.checkIn(attendance)
    );

    assertEquals(409, exception.getStatusCode().value());
    verify(repository, never()).save(any());
}

}
