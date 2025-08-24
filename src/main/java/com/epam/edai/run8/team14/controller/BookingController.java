//package com.epam.edai.run8.team14.controller;
//
//
//import com.epam.edai.run8.team14.dto.Booking.AvailableTableResponse;
//import com.epam.edai.run8.team14.dto.Booking.BookingServiceRequest;
//import com.epam.edai.run8.team14.dto.Booking.BookingServiceResponse;
//import com.epam.edai.run8.team14.service.booking.BookingService;
//import com.epam.edai.run8.team14.service.booking.BookingValidator;
//import com.epam.edai.run8.team14.service.ReservationService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.security.core.Authentication;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//import java.util.Map;
//
//@RestController
//@CrossOrigin(
//        origins = "*",
//        allowedHeaders = {
//                "Content-Type",
//                "X-Amz-Date",
//                "Authorization",
//                "X-Api-Key",
//                "X-Amz-Security-Token"
//        },
//        methods = {
//                RequestMethod.GET,
//                RequestMethod.PUT,
//                RequestMethod.POST,
//                RequestMethod.DELETE,
//                RequestMethod.OPTIONS
//        }
//)
//@RequestMapping("/bookings")
//@RequiredArgsConstructor
//public class BookingController {
//
//    private final ReservationService reservationsService;
//    private final BookingService bookingService;
//    private final BookingValidator bookingValidator;
//
//    /**
//     * Fetch available tables with slots based on location ID, date, time, and guests.
//     *
//     * @param locationId ID of the restaurant location.
//     * @param date       Reservation date in ISO format (YYYY-MM-DD).
//     * @param time       Reservation time (only show slots after this time) (HH:mm format).
//     * @param guests     Number of guests (minimum 1).
//     * @return ResponseEntity containing the results or error messages.
//     */
//    @GetMapping("/tables")
//    public ResponseEntity<?> getAvailableTables(
//            @RequestParam String locationId,
//            @RequestParam String date,
//            @RequestParam(required = false) String time,
//            @RequestParam Integer guests
//    ) {
//        try {
//            // Call the service to fetch available tables based on input parameters.
//            List<AvailableTableResponse> availableTables = reservationsService.getAvailableTables(locationId, date, time, guests);
//
//            if (availableTables.isEmpty()) {
//                return ResponseEntity.status(404).body(createErrorMessage("No available slots found for the given time and location."));
//            }
//
//            return ResponseEntity.ok(availableTables);
//
//        } catch (IllegalArgumentException ex) {
//            return ResponseEntity.status(404).body(createErrorMessage(ex.getMessage()));
//
//        } catch (Exception ex) {
//            return ResponseEntity.internalServerError().body(createErrorMessage(ex.getMessage()));
//        }
//    }
//    @PreAuthorize("hasAuthority('Customer')")
//
//    @PostMapping("/client")
//
//    public ResponseEntity<List<BookingServiceResponse>> createBookingByClient(
//
//            @RequestBody BookingServiceRequest request,
//
//            Authentication authentication) {
//
//        // Extract user details from authentication
//
//        String userEmail = authentication.getName();
//
//        // Validate booking request - will throw exceptions if invalid
//
//        bookingValidator.validateBookingRequest(request);
//
//        // Process booking
//
//        List<BookingServiceResponse> bookingResponses = bookingService.createBookingByCustomer(request, userEmail);
//
//        if (bookingResponses.isEmpty()) {
//
//            return ResponseEntity.noContent().build();
//
//        }
//
//        return ResponseEntity.ok(bookingResponses);
//
//    }
//
//    /**
//
//     * PUT API to edit a reservation by a waiter
//
//     *
//
//     * @param id The reservation ID to edit
//
//     * @param request The edit request details
//
//     * @param authentication The authentication object containing the logged-in user's details
//
//     * @return Updated booking response
//
//     */
//
//    @PreAuthorize("hasAuthority('Waiter')")
//
//    @PutMapping("/waiter/{id}")
//
//    public ResponseEntity<BookingServiceResponse> editReservationByWaiter(
//
//            @PathVariable String id,
//
//            @RequestBody BookingServiceRequest request,
//
//            Authentication authentication) {
//
//        String waiterEmail = authentication.getName();
//
//        // Validate booking request - will throw exceptions if invalid
//
//        bookingValidator.validateBookingRequest(request);
//
//        // Process the edit request
//
//        BookingServiceResponse updatedReservation =
//
//                reservationsService.editReservationByWaiter(id, request, waiterEmail);
//
//        return ResponseEntity.ok(updatedReservation);
//
//    }
//
//    private Map<String, String> createErrorMessage(String message) {
//        return Map.of("message", message);
//    }
//}

package com.epam.edai.run8.team14.controller;


import com.epam.edai.run8.team14.dto.Booking.AvailableTableResponse;

import com.epam.edai.run8.team14.dto.Booking.BookingServiceRequest;

import com.epam.edai.run8.team14.dto.Booking.BookingServiceResponse;

import com.epam.edai.run8.team14.service.booking.BookingService;

import com.epam.edai.run8.team14.service.booking.BookingValidator;

import com.epam.edai.run8.team14.service.ReservationService;

import com.epam.edai.run8.team14.service.booking.BookingValidatorEdit;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.util.List;

import java.util.Map;

@RestController

@CrossOrigin(

        origins = "*",

        allowedHeaders = {

                "Content-Type",

                "X-Amz-Date",

                "Authorization",

                "X-Api-Key",

                "X-Amz-Security-Token"

        },

        methods = {

                RequestMethod.GET,

                RequestMethod.PUT,

                RequestMethod.POST,

                RequestMethod.DELETE,

                RequestMethod.OPTIONS

        }

)

@RequestMapping("/bookings")

@RequiredArgsConstructor

public class BookingController {

    private final ReservationService reservationsService;

    private final BookingService bookingService;

    private final BookingValidator bookingValidator;

    private final BookingValidatorEdit bookingValidatorEdit;

    /**

     * Fetch available tables with slots based on location ID, date, time, and guests.

     *

     * @param locationId ID of the restaurant location.

     * @param date       Reservation date in ISO format (YYYY-MM-DD).

     * @param time       Reservation time (only show slots after this time) (HH:mm format).

     * @param guests     Number of guests (minimum 1).

     * @return ResponseEntity containing the results or error messages.

     */

    @GetMapping("/tables")

    public ResponseEntity<?> getAvailableTables(

            @RequestParam String locationId,

            @RequestParam String date,

            @RequestParam(required = false) String time,

            @RequestParam Integer guests

    ) {

        try {

            // Call the service to fetch available tables based on input parameters.

            List<AvailableTableResponse> availableTables = reservationsService.getAvailableTables(locationId, date, time, guests);

            if (availableTables.isEmpty()) {

                return ResponseEntity.status(404).body(createErrorMessage("No available slots found for the given time and location."));

            }

            return ResponseEntity.ok(availableTables);

        } catch (IllegalArgumentException ex) {

            return ResponseEntity.status(404).body(createErrorMessage(ex.getMessage()));

        } catch (Exception ex) {

            return ResponseEntity.internalServerError().body(createErrorMessage(ex.getMessage()));

        }

    }

    @PreAuthorize("hasAuthority('Customer')")

    @PostMapping("/client")

    public ResponseEntity<List<BookingServiceResponse>> createBookingByClient(

            @RequestBody BookingServiceRequest request,

            Authentication authentication) {

        // Extract user details from authentication

        String userEmail = authentication.getName();

        // Validate booking request - will throw exceptions if invalid

        bookingValidator.validateBookingRequest(request);

        // Process booking

        List<BookingServiceResponse> bookingResponses = bookingService.createBookingByCustomer(request, userEmail);

        if (bookingResponses.isEmpty()) {

            return ResponseEntity.noContent().build();

        }

        return ResponseEntity.ok(bookingResponses);

    }

    /**

     * PUT API to edit a reservation by a waiter

     *

     * @param id The reservation ID to edit

     * @param request The edit request details

     * @param authentication The authentication object containing the logged-in user's details

     * @return Updated booking response

     */

    @PreAuthorize("hasAuthority('Waiter')")

    @PutMapping("/waiter/{id}")

    public ResponseEntity<BookingServiceResponse> editReservationByWaiter(

            @PathVariable String id,

            @RequestBody BookingServiceRequest request,

            Authentication authentication) {

        String waiterEmail = authentication.getName();

        // Validate booking request - will throw exceptions if invalid

        bookingValidatorEdit.validateBookingRequest(request,id);

        // Process the edit request

        BookingServiceResponse updatedReservation =

                reservationsService.editReservationByWaiter(id, request, waiterEmail);

        return ResponseEntity.ok(updatedReservation);

    }

    private Map<String, String> createErrorMessage(String message) {

        return Map.of("message", message);

    }

}
