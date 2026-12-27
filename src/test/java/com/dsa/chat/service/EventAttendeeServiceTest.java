
package com.dsa.chat.service;

import com.dsa.chat.domain.EventAttendee;
import com.dsa.chat.domain.EventAttendeeAddUpdateRequest;
import com.dsa.chat.domain.EventAttendeeAddUpdateResponse;
import com.dsa.chat.domain.EventAttendeeListResponse;
import com.dsa.chat.repository.EventAttendeeRepositoryImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EventAttendeeServiceTest {

    @Mock
    private EventAttendeeRepositoryImpl eventAttendeeRepository;

    @InjectMocks
    private EventAttendeeService eventAttendeeService;

    private static final UUID EVENT_ID = UUID.randomUUID();

    private static final long USER_ID = 1L;


    // =====================================================
    // FIND ATTENDEES BY EVENT
    // =====================================================

    @Test
    public void findAttendeesByEventTest() {

        EventAttendee eventAttendee = new EventAttendee();

        eventAttendee.setEventId(EVENT_ID);
        eventAttendee.setUserId(USER_ID);

        List<EventAttendee> expected = List.of(eventAttendee);

        when(eventAttendeeRepository.findAttendeesByEvent(EVENT_ID))
                .thenReturn(expected);

        EventAttendeeListResponse response =
                eventAttendeeService.findAttendeesByEvent(EVENT_ID);

        assertNotNull(response);
        assertEquals(expected, response.getList());

        verify(eventAttendeeRepository, times(1))
                .findAttendeesByEvent(EVENT_ID);
    }


    @Test
    public void findAttendeesByEventEmptyListTest() {

        List<EventAttendee> expected = List.of();

        when(eventAttendeeRepository.findAttendeesByEvent(EVENT_ID))
                .thenReturn(expected);

        EventAttendeeListResponse response =
                eventAttendeeService.findAttendeesByEvent(EVENT_ID);

        assertNotNull(response);
        assertNotNull(response.getList());
        assertTrue(response.getList().isEmpty());

        verify(eventAttendeeRepository, times(1))
                .findAttendeesByEvent(EVENT_ID);
    }


    // =====================================================
    // SAVE ATTENDANCE
    // =====================================================

    @Test
    public void saveAttendanceTest() {

        EventAttendeeAddUpdateRequest request =
                createRequest();

        when(eventAttendeeRepository.saveAttendance(request))
                .thenReturn(1);

        EventAttendeeAddUpdateResponse response =
                eventAttendeeService.saveAttendance(request);

        assertNotNull(response);
        assertNotNull(response.getEventAttendee());

        EventAttendee actual = response.getEventAttendee();

        assertEquals(EVENT_ID, actual.getEventId());
        assertEquals(USER_ID, actual.getUserId());

        assertEquals(
                request.getAttendanceStatus(),
                actual.getAttendanceStatus()
        );

        assertNotNull(actual.getRespondedAt());

        verify(eventAttendeeRepository, times(1))
                .saveAttendance(request);
    }


    @Test
    public void saveAttendanceNullRequestTest() {

        EventAttendeeAddUpdateResponse response =
                eventAttendeeService.saveAttendance(null);

        assertNotNull(response);
        assertNull(response.getEventAttendee());

        verifyNoInteractions(eventAttendeeRepository);
    }


    @Test
    public void saveAttendanceNoRowsInsertedTest() {

        EventAttendeeAddUpdateRequest request =
                createRequest();

        when(eventAttendeeRepository.saveAttendance(request))
                .thenReturn(0);

        EventAttendeeAddUpdateResponse response =
                eventAttendeeService.saveAttendance(request);

        assertNotNull(response);
        assertNull(response.getEventAttendee());

        verify(eventAttendeeRepository, times(1))
                .saveAttendance(request);
    }


    @Test
    public void saveAttendanceRepositoryExceptionTest() {

        EventAttendeeAddUpdateRequest request =
                createRequest();

        when(eventAttendeeRepository.saveAttendance(request))
                .thenThrow(
                        new RuntimeException("Failed to save attendance")
                );

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> eventAttendeeService.saveAttendance(request)
        );

        assertEquals(
                "Failed to save attendance",
                exception.getMessage()
        );

        verify(eventAttendeeRepository, times(1))
                .saveAttendance(request);
    }


    // =====================================================
    // UPDATE ATTENDANCE
    // =====================================================

    @Test
    public void updateAttendanceTest() {

        EventAttendeeAddUpdateRequest request =
                createRequest();

        when(eventAttendeeRepository.updateAttendance(request))
                .thenReturn(1);

        EventAttendeeAddUpdateResponse response =
                eventAttendeeService.updateAttendance(request);

        assertNotNull(response);
        assertNotNull(response.getEventAttendee());

        EventAttendee actual = response.getEventAttendee();

        assertEquals(EVENT_ID, actual.getEventId());
        assertEquals(USER_ID, actual.getUserId());

        assertEquals(
                request.getAttendanceStatus(),
                actual.getAttendanceStatus()
        );

        assertNotNull(actual.getRespondedAt());

        verify(eventAttendeeRepository, times(1))
                .updateAttendance(request);
    }


    @Test
    public void updateAttendanceNullRequestTest() {

        EventAttendeeAddUpdateResponse response =
                eventAttendeeService.updateAttendance(null);

        assertNotNull(response);
        assertNull(response.getEventAttendee());

        verifyNoInteractions(eventAttendeeRepository);
    }


    @Test
    public void updateAttendanceNoRowsUpdatedTest() {

        EventAttendeeAddUpdateRequest request =
                createRequest();

        when(eventAttendeeRepository.updateAttendance(request))
                .thenReturn(0);

        EventAttendeeAddUpdateResponse response =
                eventAttendeeService.updateAttendance(request);

        assertNotNull(response);
        assertNull(response.getEventAttendee());

        verify(eventAttendeeRepository, times(1))
                .updateAttendance(request);
    }


    @Test
    public void updateAttendanceRepositoryExceptionTest() {

        EventAttendeeAddUpdateRequest request =
                createRequest();

        when(eventAttendeeRepository.updateAttendance(request))
                .thenThrow(
                        new RuntimeException("Failed to update attendance")
                );

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> eventAttendeeService.updateAttendance(request)
        );

        assertEquals(
                "Failed to update attendance",
                exception.getMessage()
        );

        verify(eventAttendeeRepository, times(1))
                .updateAttendance(request);
    }


    // =====================================================
    // TEST DATA
    // =====================================================

    private EventAttendeeAddUpdateRequest createRequest() {

        EventAttendeeAddUpdateRequest request =
                new EventAttendeeAddUpdateRequest();

        request.setEventId(EVENT_ID);
        request.setUserId(USER_ID);

        return request;
    }

}
