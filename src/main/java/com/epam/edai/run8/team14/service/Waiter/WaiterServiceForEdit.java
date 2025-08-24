package com.epam.edai.run8.team14.service.Waiter;

import com.epam.edai.run8.team14.exception.CustomExceptions;

import com.epam.edai.run8.team14.model.Waiter;

import com.epam.edai.run8.team14.model.Reservation;

import com.epam.edai.run8.team14.repository.WaiterRepository;

import com.epam.edai.run8.team14.repository.ReservationRepository;

import com.epam.edai.run8.team14.utils.TimeSlotUtil;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.time.LocalTime;

import java.util.ArrayList;

import java.util.Comparator;

import java.util.List;

@Service

@RequiredArgsConstructor

public class WaiterServiceForEdit {

    private final WaiterRepository waiterRepository;           // Repository for Waiter operations

    private final ReservationRepository reservationRepository; // Repository for Reservation operations

    /**

     * Finds the least busy waiter for a given location, date, and time slot.

     *

     * @param locationId Location ID where waiters are assigned.

     * @param reservationDate The reservation date.

     * @param reservationTimeSlot The time slot being reserved.

     * @return The least busy waiter who is available.

     */

    public Waiter findLeastBusyWaiter(String locationId, String reservationDate, String reservationTimeSlot) {

        // Fetch all waiters for this location

        List<Waiter> waiters = waiterRepository.findByLocationId(locationId);

        if (waiters.isEmpty()) {

            throw new CustomExceptions.ResourceNotFoundException("No waiters available for location ID: " + locationId);

        }

        // Filter waiters to exclude conflicts in time slots

        List<Waiter> availableWaiters = waiters.stream()

                .filter(waiter -> !hasConflictingReservation(waiter, reservationDate, reservationTimeSlot))

                .toList();

        if (availableWaiters.isEmpty()) {

            throw new CustomExceptions.ResourceNotFoundException("No waiters available for the specified time slot: " + reservationTimeSlot);

        }

        // Find the least busy waiter with the fewest assigned reservations

        int minReservations = availableWaiters.stream()

                .mapToInt(waiter -> waiter.getReservationIds().size())

                .min()

                .orElse(Integer.MAX_VALUE);

        // Collect all waiters with the minimum reservations

        List<Waiter> leastBusyWaiters = availableWaiters.stream()

                .filter(waiter -> waiter.getReservationIds().size() == minReservations)

                .toList();

        // Return the least busy waiter (with a tie-breaker on ID)

        return leastBusyWaiters.stream()

                .min(Comparator.comparing(Waiter::getEmailId))

                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("No least-busy waiter could be determined."));

    }

    /**

     * Update assigned reservations for a waiter when a reservation is made.

     */

    public void updateWaiterReservations(Waiter waiter, String reservationId) {

        // Add the reservation to the waiter

        List<String> reservations = new ArrayList<>(waiter.getReservationIds());

        if (!reservations.contains(reservationId)) {

            reservations.add(reservationId);

            waiter.setReservationIds(reservations);

            waiterRepository.save(waiter);

        }

    }

    /**

     * Removes reservations assigned to a waiter after cancellation.

     */

    public  void updateWaiterAssignmentsAfterCancelling(Reservation reservation) {

        String waiterId = reservation.getWaiterId();

        // Fetch the waiter

        Waiter waiter = waiterRepository.findById(waiterId)

                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Waiter not found for ID: " + waiterId));

        // Remove reservation from the waiter’s assigned reservations

        List<String> reservations = new ArrayList<>(waiter.getReservationIds());

        if (reservations.remove(reservation.getId())) {

            waiter.setReservationIds(reservations);

            waiterRepository.save(waiter);

        }

    }

    /**

     * Check if a specific waiter has a conflicting reservation during a time slot.

     */

    private boolean hasConflictingReservation(Waiter waiter, String reservationDate, String startTime) {

        List<String> assignedReservationIds = waiter.getReservationIds();

        for (String reservationId : assignedReservationIds) {

            Reservation reservation = reservationRepository.findById(reservationId);

            if (reservation == null) {

                continue; // Skip if reservation doesn't exist

            }

            // Check time conflicts only for the same reservation date

            if (reservation.getDate().equals(reservationDate)) {

                LocalTime reservationStart = LocalTime.parse(TimeSlotUtil.getStartTimeFromSlot(reservation.getTimeSlot()));

                LocalTime reservationEnd = LocalTime.parse(TimeSlotUtil.getStartTimeFromSlot(reservation.getTimeSlot()));

                LocalTime requestedStart = LocalTime.parse(startTime);

                if (!requestedStart.isBefore(reservationStart) && !requestedStart.isAfter(reservationEnd)) {

                    // Time conflict detected

                    return true;

                }

            }

        }

        return false; // No time conflicts found

    }

}
