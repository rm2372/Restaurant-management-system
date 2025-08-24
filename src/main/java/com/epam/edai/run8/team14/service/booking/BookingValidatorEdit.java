package com.epam.edai.run8.team14.service.booking;


import com.epam.edai.run8.team14.dto.Booking.BookingServiceRequest;

import com.epam.edai.run8.team14.exception.CustomExceptions;

import com.epam.edai.run8.team14.exception.CustomExceptions.InvalidRequestException;

import com.epam.edai.run8.team14.model.Location;

import com.epam.edai.run8.team14.model.ResTable;

import com.epam.edai.run8.team14.repository.LocationRepository;

import com.epam.edai.run8.team14.repository.ResTableRepository;

import com.epam.edai.run8.team14.repository.ReservationRepository;

import com.epam.edai.run8.team14.service.Waiter.WaiterServiceForEdit;

import com.epam.edai.run8.team14.utils.TimeSlotUtil;

import org.springframework.stereotype.Component;

import java.time.LocalDate;

import java.time.LocalTime;

import java.time.format.DateTimeFormatter;

import java.time.format.DateTimeParseException;

import static com.epam.edai.run8.team14.utils.TimeSlotUtil.getSlotForEndTime;

import static com.epam.edai.run8.team14.utils.TimeSlotUtil.getSlotForStartTime;

/**

 * Validator for booking requests

 */

@Component

public class BookingValidatorEdit {

    private final ReservationRepository reservationRepository;

    private final LocationRepository locationRepository;

    private final ResTableRepository resTableRepository;

    private final WaiterServiceForEdit waiterServiceForEdit;

    public BookingValidatorEdit(ReservationRepository reservationRepository,

                                LocationRepository locationRepository,

                                ResTableRepository resTableRepository,

                                WaiterServiceForEdit waiterServiceForEdit) {

        this.reservationRepository = reservationRepository;

        this.locationRepository = locationRepository;

        this.resTableRepository = resTableRepository;

        this.waiterServiceForEdit = waiterServiceForEdit;

    }

    /**

     * Validates booking request fields

     *

     * @param request The booking request to validate

     * @throws InvalidRequestException if validation fails

     */

    public void validateBookingRequest(BookingServiceRequest request, String id) {

        // Check if request is null

        if (request == null) {

            throw new InvalidRequestException("Booking request cannot be null");

        }

        // Validate date

        String date = request.getDate();

        if (date == null || date.trim().isEmpty()) {

            throw new InvalidRequestException("Date is required");

        }

        if (!isValidBookingDate(date)) {

            throw new InvalidRequestException(

                    "Invalid booking date. Date must be today or in the future in the format 'YYYY-MM-DD'."

            );

        }


        // Validate location

        String locationId = id.substring(10,16);

//        if (locationId == null || locationId.trim().isEmpty()) {

//

//            throw new InvalidRequestException("Location ID is required");

//

//        }

//

//        Location location = locationRepository.findById(locationId);

//

//        if(location==null) throw new CustomExceptions.ResourceNotFoundException("Location not found with id: " + locationId);

        // Validate table number

        String tableId = request.getTableNumber();

        if (tableId == null || tableId.trim().isEmpty()) {

            throw new InvalidRequestException("Table number is required");

        }

        if (!locationHasTable(locationId, tableId)) {

            throw new CustomExceptions.ResourceNotFoundException("Table not found for location: " + locationId);

        }

        // Validate guests number

//        String guestsNumberStr = request.getGuestsNumber();
//
//        if (guestsNumberStr == null || guestsNumberStr.trim().isEmpty()) {
//
//            throw new InvalidRequestException("Guests number is required");
//
//        }
//
////        if (request.getGuestsNumber() == null) {
////            request.setGuestsNumber(String.valueOf(existingReservation.getNoOfGuests()));
////        }
//
//
//        Integer guestNumber;
//
//        try {
//
//            guestNumber = Integer.parseInt(guestsNumberStr);
//
//            if (guestNumber <= 0) {
//
//                throw new InvalidRequestException("Guest number cannot be negative or zero");
//
//            }
//
//        } catch (NumberFormatException e) {
//
//            throw new InvalidRequestException("Invalid guest number format");
//
//        }
//
//        if (!validateTableCapacity(tableId, guestNumber)) {
//
//            throw new InvalidRequestException("Number of guests exceeds the table's capacity");
//
//        }

        // Validate time format

        String startTime = request.getTimeFrom();

        String endTime = request.getTimeTo();

        if (startTime == null || startTime.trim().isEmpty()) {

            throw new InvalidRequestException("Start time is required");

        }

        if (endTime == null || endTime.trim().isEmpty()) {

            throw new InvalidRequestException("End time is required");

        }

        if (!isValidTimeFormat(startTime) || !isValidTimeFormat(endTime)) {

            throw new InvalidRequestException("Invalid booking time. Enter time in HH:mm format.");

        }

        String timeSlot1 = getSlotForStartTime(startTime);

        String timeSlot2 = getSlotForEndTime(endTime);

        if (timeSlot1 == null || timeSlot2 == null) {

            throw new InvalidRequestException("Invalid slot timings. Ensure 'timeFrom' and 'timeTo' match available slot ranges");

        }

        // Validate if time is not in the past

        if (isPastTimeToday(date, startTime)) {

            throw new InvalidRequestException(

                    "Invalid booking time. Cannot reserve slots for a past time today."

            );

        }

    }

    /**

     * Check if the date is today or in the future

     */

    public boolean isValidBookingDate(String date) {

        try {

            LocalDate bookingDate = LocalDate.parse(date, DateTimeFormatter.ISO_DATE);

            return !bookingDate.isBefore(LocalDate.now());

        } catch (DateTimeParseException e) {

            return false;

        }

    }


    /**

     * Check if the time is in the past for today's bookings

     */

    public boolean isPastTimeToday(String bookingDate, String startTime) {

        try {

            LocalTime bookingTime = LocalTime.parse(startTime, DateTimeFormatter.ofPattern("HH:mm"));

            LocalDate reservationDate = LocalDate.parse(bookingDate, DateTimeFormatter.ISO_DATE);

            LocalTime currentTime = TimeSlotUtil.getISTTime();

            LocalDate currentDate = LocalDate.now();

            return reservationDate.isEqual(currentDate) && bookingTime.isBefore(currentTime);

        } catch (DateTimeParseException e) {

            return true; // Treat invalid inputs as past time

        }

    }

    /**

     * Check if location has the specified table

     */

    public boolean locationHasTable(String locationId, String tableId) {

        Location location = locationRepository.findById(locationId);

        return location != null && location.getTables().contains(tableId);

    }

    /**

     * Validate table capacity for the number of guests

     */

    public boolean validateTableCapacity(String tableId, Integer guestNumber) {

        ResTable table = resTableRepository.findById(tableId).orElse(null);

        return table != null && guestNumber <= table.getCapacity();

    }

    /**

     * Validate time format (HH:mm)

     */

    public boolean isValidTimeFormat(String time) {

        try {

            LocalTime.parse(time, DateTimeFormatter.ofPattern("HH:mm"));

            return true;

        } catch (DateTimeParseException e) {

            return false;

        }

    }

}

