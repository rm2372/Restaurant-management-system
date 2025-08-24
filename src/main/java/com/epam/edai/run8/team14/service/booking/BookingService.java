package com.epam.edai.run8.team14.service.booking;

import com.epam.edai.run8.team14.dto.Booking.BookingServiceRequest;

import com.epam.edai.run8.team14.dto.Booking.BookingServiceResponse;

import com.epam.edai.run8.team14.exception.CustomExceptions.*;

import com.epam.edai.run8.team14.model.Reservation;

import com.epam.edai.run8.team14.model.Waiter;

import com.epam.edai.run8.team14.repository.LocationRepository;

import com.epam.edai.run8.team14.repository.ReservationRepository;

import com.epam.edai.run8.team14.repository.ResTableRepository;

import com.epam.edai.run8.team14.service.Waiter.WaiterServiceForEdit;
import com.epam.edai.run8.team14.utils.TimeSlotUtil;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.*;

import java.util.stream.Collectors;

import static com.epam.edai.run8.team14.utils.TimeSlotUtil.getSlotForEndTime;

import static com.epam.edai.run8.team14.utils.TimeSlotUtil.getSlotForStartTime;

/**

 * Service class for managing client booking operations

 */

@Service

@RequiredArgsConstructor

public class BookingService {

    private final ReservationRepository reservationRepository;

    private final LocationRepository locationRepository;

    private final ResTableRepository resTableRepository;

    private final WaiterServiceForEdit waiterServiceForEdit;



    /**

     * Process a booking request and create reservations

     *

     * @param request The booking request details

     * @param userEmail The email of the user making the booking

     * @return List of booking responses

     */

    public List<BookingServiceResponse> createBookingByCustomer(BookingServiceRequest request, String userEmail) {

        // Get location

        // Get table and validate capacity

        // Parse time slots

        String startTime = request.getTimeFrom();

        String endTime = request.getTimeTo();

        String locationId=request.getLocationId();

        String tableId=request.getTableNumber();

        String guestNumber=request.getGuestsNumber();

        String timeSlot1 = getSlotForStartTime(startTime);

        String timeSlot2 = getSlotForEndTime(endTime);


        // Get slot range

        int startSlot = Integer.parseInt(timeSlot1.substring(timeSlot1.length() - 1));

        int endSlot = Integer.parseInt(timeSlot2.substring(timeSlot2.length() - 1));

        // Clean pre-order list

        List<String> preOrder = Optional.ofNullable(request.getPreOrder())

                .orElse(new ArrayList<>())

                .stream()

                .filter(item -> item != null && !item.trim().isEmpty())

                .collect(Collectors.toList());

        // Get least busy waiter

        String date = request.getDate();



        // Create reservations for each slot

        List<BookingServiceResponse> bookingResponses = new ArrayList<>();

        for (int i = startSlot; i <= endSlot; i++) {

            String slot = "slot" + i;

            String reservationId = date + locationId + tableId + slot;

            // Check if slot is already reserved

            Reservation existingReservation = reservationRepository.findById(reservationId);

            if (existingReservation!=null && "Reserved".equalsIgnoreCase(existingReservation.getStatus())) {

                throw new SlotAlreadyReservedException("The table is already reserved for slot: " + slot);

            }
            Waiter leastBusyWaiter = waiterServiceForEdit.findLeastBusyWaiter(locationId, date, startTime);

            if (leastBusyWaiter == null) {

                throw new ResourceNotFoundException("No waiter available for the specified location");

            }
            // Create reservation

            Reservation newReservation = new Reservation();

            newReservation.setId(reservationId);

            newReservation.setUserId(userEmail);

            newReservation.setStatus("Reserved");

            newReservation.setLocationAddress(locationId);

            newReservation.setTableId(tableId);

            newReservation.setDate(date);

            newReservation.setTimeSlot(slot);

            newReservation.setPreOrder(preOrder);

            newReservation.setNoOfGuests(Integer.parseInt(guestNumber));

            newReservation.setFeedbackId("");

            newReservation.setBookedAt(TimeSlotUtil.getISTTime());

            newReservation.setWaiterId(leastBusyWaiter.getEmailId());

            newReservation.setBookedBy("CUSTOMER");

            newReservation.setBookedFor("CUSTOMER");

            // Save reservation

            reservationRepository.save(newReservation);

            // Update waiter reservations

            waiterServiceForEdit.updateWaiterReservations(leastBusyWaiter, reservationId);

            // Add to response list

            bookingResponses.add(BookingServiceResponse.fromReservation(newReservation));

        }

        return bookingResponses;

    }



}
