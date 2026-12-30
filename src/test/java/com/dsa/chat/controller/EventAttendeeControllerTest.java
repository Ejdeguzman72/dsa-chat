
package com.dsa.chat.controller;

import com.dsa.chat.domain.*;
import com.dsa.chat.service.EventAttendeeService;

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
public class EventAttendeeControllerTest {

    @Mock
    private EventAttendeeService eventAttendeeService;

    @InjectMocks
    private EventAttendeeController eventAttendeeController;

    private static final UUID EVENT_ID = UUID.randomUUID();

    private static final long USER_ID = 1L;


    // =====================================================
    // RETRIEVE ATTENDEES BY EVENT
    // =====================================================

    @Test
    public void retrieveAllEventAttendeesByEventTest() {

        EventAttendeeListResponse expected =
                new EventAttendeeListResponse();

        expected.setList(List.of(createEventAttendee()));

        when(eventAttendeeService.findAttendeesByEvent(EVENT_ID))
                .thenReturn(expected);

        EventAttendeeListResponse actual =
                eventAttendeeController
                        .retrieveAllEventAttendeesByEvent(EVENT_ID);

        assertNotNull(actual);
        assertSame(expected, actual);
        assertEquals(1, actual.getList().size());

        assertEquals(
                EVENT_ID,
                actual.getList().get(0).getEventId()
        );

        assertEquals(
                USER_ID,
                actual.getList().get(0).getUserId()
        );

        verify(eventAttendeeService, times(1))
                .findAttendeesByEvent(EVENT_ID);
    }


    @Test
    public void retrieveAllEventAttendeesByEventEmptyListTest() {

        EventAttendeeListResponse expected =
                new EventAttendeeListResponse();

        expected.setList(List.of());

        when(eventAttendeeService.findAttendeesByEvent(EVENT_ID))
                .thenReturn(expected);

        EventAttendeeListResponse actual =
                eventAttendeeController
                        .retrieveAllEventAttendeesByEvent(EVENT_ID);

        assertNotNull(actual);
        assertNotNull(actual.getList());
        assertTrue(actual.getList().isEmpty());

        verify(eventAttendeeService, times(1))
                .findAttendeesByEvent(EVENT_ID);
    }


    @Test
    public void retrieveAllEventAttendeesByEventNullIdTest() {

        EventAttendeeListResponse expected =
                new EventAttendeeListResponse();

        expected.setList(List.of());

        when(eventAttendeeService.findAttendeesByEvent(null))
                .thenReturn(expected);

        EventAttendeeListResponse actual =
                eventAttendeeController
                        .retrieveAllEventAttendeesByEvent(null);

        assertNotNull(actual);
        assertSame(expected, actual);

        verify(eventAttendeeService, times(1))
                .findAttendeesByEvent(null);
    }


    @Test
    public void retrieveAllEventAttendeesByEventExceptionTest() {

        when(eventAttendeeService.findAttendeesByEvent(EVENT_ID))
                .thenThrow(
                        new RuntimeException("Failed to retrieve attendees")
                );

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> eventAttendeeController
                        .retrieveAllEventAttendeesByEvent(EVENT_ID)
        );

        assertEquals(
                "Failed to retrieve attendees",
                exception.getMessage()
        );

        verify(eventAttendeeService, times(1))
                .findAttendeesByEvent(EVENT_ID);
    }


    // =====================================================
    // SAVE ATTENDANCE
    // =====================================================

    @Test
    public void saveAttendanceTest() {

        EventAttendeeAddUpdateRequest request =
                createRequest();

        EventAttendeeAddUpdateResponse expected =
                new EventAttendeeAddUpdateResponse();

        expected.setEventAttendee(createEventAttendee());

        when(eventAttendeeService.saveAttendance(request))
                .thenReturn(expected);

        EventAttendeeAddUpdateResponse actual =
                eventAttendeeController.saveAttendance(request);

        assertNotNull(actual);
        assertSame(expected, actual);
        assertNotNull(actual.getEventAttendee());

        assertEquals(
                EVENT_ID,
                actual.getEventAttendee().getEventId()
        );

        assertEquals(
                USER_ID,
                actual.getEventAttendee().getUserId()
        );

        verify(eventAttendeeService, times(1))
                .saveAttendance(request);
    }


    @Test
    public void saveAttendanceFailedTest() {

        EventAttendeeAddUpdateRequest request =
                createRequest();

        EventAttendeeAddUpdateResponse expected =
                new EventAttendeeAddUpdateResponse();

        when(eventAttendeeService.saveAttendance(request))
                .thenReturn(expected);

        EventAttendeeAddUpdateResponse actual =
                eventAttendeeController.saveAttendance(request);

        assertNotNull(actual);
        assertSame(expected, actual);
        assertNull(actual.getEventAttendee());

        verify(eventAttendeeService, times(1))
                .saveAttendance(request);
    }


    @Test
    public void saveAttendanceNullRequestTest() {

        EventAttendeeAddUpdateResponse expected =
                new EventAttendeeAddUpdateResponse();

        when(eventAttendeeService.saveAttendance(null))
                .thenReturn(expected);

        EventAttendeeAddUpdateResponse actual =
                eventAttendeeController.saveAttendance(null);

        assertNotNull(actual);
        assertSame(expected, actual);
        assertNull(actual.getEventAttendee());

        verify(eventAttendeeService, times(1))
                .saveAttendance(null);
    }


    @Test
    public void saveAttendanceExceptionTest() {

        EventAttendeeAddUpdateRequest request =
                createRequest();

        when(eventAttendeeService.saveAttendance(request))
                .thenThrow(
                        new RuntimeException("Failed to save attendance")
                );

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> eventAttendeeController.saveAttendance(request)
        );

        assertEquals(
                "Failed to save attendance",
                exception.getMessage()
        );

        verify(eventAttendeeService, times(1))
                .saveAttendance(request);
    }


    // =====================================================
    // UPDATE ATTENDANCE
    // =====================================================

    @Test
    public void updateAttendanceTest() {

        EventAttendeeAddUpdateRequest request =
                createRequest();

        EventAttendeeAddUpdateResponse expected =
                new EventAttendeeAddUpdateResponse();

        expected.setEventAttendee(createEventAttendee());

        when(eventAttendeeService.updateAttendance(request))
                .thenReturn(expected);

        EventAttendeeAddUpdateResponse actual =
                eventAttendeeController.updateAttendance(request);

        assertNotNull(actual);
        assertSame(expected, actual);
        assertNotNull(actual.getEventAttendee());

        assertEquals(
                EVENT_ID,
                actual.getEventAttendee().getEventId()
        );

        assertEquals(
                USER_ID,
                actual.getEventAttendee().getUserId()
        );

        verify(eventAttendeeService, times(1))
                .updateAttendance(request);
    }


    @Test
    public void updateAttendanceFailedTest() {

        EventAttendeeAddUpdateRequest request =
                createRequest();

        EventAttendeeAddUpdateResponse expected =
                new EventAttendeeAddUpdateResponse();

        when(eventAttendeeService.updateAttendance(request))
                .thenReturn(expected);

        EventAttendeeAddUpdateResponse actual =
                eventAttendeeController.updateAttendance(request);

        assertNotNull(actual);
        assertSame(expected, actual);
        assertNull(actual.getEventAttendee());

        verify(eventAttendeeService, times(1))
                .updateAttendance(request);
    }


    @Test
    public void updateAttendanceNullRequestTest() {

        EventAttendeeAddUpdateResponse expected =
                new EventAttendeeAddUpdateResponse();

        when(eventAttendeeService.updateAttendance(null))
                .thenReturn(expected);

        EventAttendeeAddUpdateResponse actual =
                eventAttendeeController.updateAttendance(null);

        assertNotNull(actual);
        assertSame(expected, actual);
        assertNull(actual.getEventAttendee());

        verify(eventAttendeeService, times(1))
                .updateAttendance(null);
    }


    @Test
    public void updateAttendanceExceptionTest() {

        EventAttendeeAddUpdateRequest request =
                createRequest();

        when(eventAttendeeService.updateAttendance(request))
                .thenThrow(
                        new RuntimeException("Failed to update attendance")
                );

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> eventAttendeeController.updateAttendance(request)
        );

        assertEquals(
                "Failed to update attendance",
                exception.getMessage()
        );

        verify(eventAttendeeService, times(1))
                .updateAttendance(request);
    }


    // =====================================================
    // HELPER METHODS
    // =====================================================

    private EventAttendeeAddUpdateRequest createRequest() {

        EventAttendeeAddUpdateRequest request =
                new EventAttendeeAddUpdateRequest();

        request.setEventId(EVENT_ID);
        request.setUserId(USER_ID);

        return request;
    }


    private EventAttendee createEventAttendee() {

        EventAttendee eventAttendee = new EventAttendee();

        eventAttendee.setEventId(EVENT_ID);
        eventAttendee.setUserId(USER_ID);

        return eventAttendee;
    }
}
