package com.epam.edp.demo;


import com.epam.edai.run8.team14.exception.CustomExceptions;

import com.epam.edai.run8.team14.model.Reservation;

import com.epam.edai.run8.team14.model.Waiter;

import com.epam.edai.run8.team14.repository.ReservationRepository;

import com.epam.edai.run8.team14.repository.WaiterRepository;


import com.epam.edai.run8.team14.service.Waiter.WaiterServiceForEdit;
import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;

import org.mockito.Mock;

import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;

import java.util.Arrays;

import java.util.Collections;

import java.util.List;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

public class WaiterServiceForEditTest {

    @Mock

    private WaiterRepository waiterRepository;

    @Mock

    private ReservationRepository reservationRepository;

    @InjectMocks

    private WaiterServiceForEdit waiterService;

    private Waiter waiter1;

    private Waiter waiter2;

    private Waiter waiter3;

    private Reservation reservation1;

    private Reservation reservation2;

    @BeforeEach

    void setUp() {

        // Setup test waiters

        waiter1 = new Waiter();

        waiter1.setEmailId("waiter1@example.com");

        waiter1.setReservationIds(new ArrayList<>(Arrays.asList("res1", "res2")));

        waiter2 = new Waiter();

        waiter2.setEmailId("waiter2@example.com");

        waiter2.setReservationIds(new ArrayList<>(Collections.singletonList("res3")));

        waiter3 = new Waiter();

        waiter3.setEmailId("waiter3@example.com");

        waiter3.setReservationIds(new ArrayList<>());

        // Setup test reservations

        reservation1 = new Reservation();

        reservation1.setId("res1");

        reservation1.setDate("2023-06-01");

        reservation1.setTimeSlot("18:00-19:00");

        reservation1.setWaiterId(waiter1.getEmailId());

        reservation2 = new Reservation();

        reservation2.setId("res3");

        reservation2.setDate("2023-06-01");

        reservation2.setTimeSlot("19:00-20:00");

        reservation2.setWaiterId(waiter2.getEmailId());

        reservation1 = new Reservation();

        reservation1.setId("res4");

        reservation1.setDate("2023-06-09");

        reservation1.setTimeSlot("18:00-19:00");

        reservation1.setWaiterId(waiter1.getEmailId());

    }

    @Test

    void testFindLeastBusyWaiter_NoWaitersForLocation() {

        // Given

        String locationId = "nonExistentLocation";

        String reservationDate = "2023-06-01";

        String timeSlot = "18:00";

        when(waiterRepository.findByLocationId(locationId)).thenReturn(Collections.emptyList());

        // When & Then

        Exception exception = assertThrows(CustomExceptions.ResourceNotFoundException.class, () -> {

            waiterService.findLeastBusyWaiter(locationId, reservationDate, timeSlot);

        });

        assertTrue(exception.getMessage().contains("No waiters available for location ID"));

        verify(waiterRepository).findByLocationId(locationId);

    }


    @Test

    void testFindLeastBusyWaiter_WhenMultipleWaitersHaveSameLoad() {

        // Given

        String locationId = "loc1";

        String reservationDate = "2023-06-02"; // Different date than existing reservations

        String timeSlot = "18:00";

        // Both waiters have 1 reservation

        waiter2.setReservationIds(new ArrayList<>(Collections.singletonList("res3")));

        waiter3.setReservationIds(new ArrayList<>(Collections.singletonList("res4")));

        when(waiterRepository.findByLocationId(locationId))

                .thenReturn(Arrays.asList(waiter2, waiter3));

        // Reservations on different date, so no conflicts

        Reservation res3 = new Reservation();

        res3.setDate("2023-06-01");

        res3.setTimeSlot("19:00-20:00");

        Reservation res4 = new Reservation();

        res4.setDate("2023-06-01");

        res4.setTimeSlot("19:00-20:00");

        when(reservationRepository.findById("res3")).thenReturn(res3);

        when(reservationRepository.findById("res4")).thenReturn(res4);

        // When

        Waiter result = waiterService.findLeastBusyWaiter(locationId, reservationDate, timeSlot);

        // Then

        assertNotNull(result);

        // Should select waiter with lexicographically smaller emailId when tie

        assertEquals("waiter2@example.com", result.getEmailId());

    }

    @Test

    void testUpdateWaiterReservations_NewReservation() {

        // Given

        String reservationId = "newRes";

        List<String> updatedReservations = new ArrayList<>(waiter1.getReservationIds());

        updatedReservations.add(reservationId);

        // When

        waiterService.updateWaiterReservations(waiter1, reservationId);

        // Then

        verify(waiterRepository).save(waiter1);

        assertEquals(updatedReservations, waiter1.getReservationIds());

        assertTrue(waiter1.getReservationIds().contains(reservationId));

    }


    @Test

    void testUpdateWaiterAssignmentsAfterCancelling_ExistingReservation() {

        // Given

        Reservation reservation = new Reservation();

        reservation.setId("res1");

        reservation.setWaiterId(waiter1.getEmailId());

        when(waiterRepository.findById(waiter1.getEmailId())).thenReturn(Optional.of(waiter1));

        List<String> expectedReservations = new ArrayList<>(waiter1.getReservationIds());

        expectedReservations.remove("res1");

        // When

        waiterService.updateWaiterAssignmentsAfterCancelling(reservation);

        // Then

        verify(waiterRepository).findById(waiter1.getEmailId());

        verify(waiterRepository).save(waiter1);

        assertEquals(expectedReservations, waiter1.getReservationIds());

        assertFalse(waiter1.getReservationIds().contains("res1"));

    }

    @Test

    void testUpdateWaiterAssignmentsAfterCancelling_WaiterNotFound() {

        // Given

        Reservation reservation = new Reservation();

        reservation.setId("res1");

        reservation.setWaiterId("nonExistentWaiter");

        when(waiterRepository.findById("nonExistentWaiter")).thenReturn(Optional.empty());

        // When & Then

        Exception exception = assertThrows(CustomExceptions.ResourceNotFoundException.class, () -> {

            waiterService.updateWaiterAssignmentsAfterCancelling(reservation);

        });

        assertTrue(exception.getMessage().contains("Waiter not found for ID"));

        verify(waiterRepository).findById("nonExistentWaiter");

        verify(waiterRepository, never()).save(any());

    }

}
