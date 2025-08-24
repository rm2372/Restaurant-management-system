package com.epam.edai.run8.team14.controller;

import com.epam.edai.run8.team14.dto.Booking.BookingServiceRequest;
import com.epam.edai.run8.team14.dto.Booking.BookingServiceResponse;
import com.epam.edai.run8.team14.dto.Booking.ReservationHistoryResponse;
import com.epam.edai.run8.team14.exception.CustomExceptions;
import com.epam.edai.run8.team14.service.booking.BookingValidator;
import com.epam.edai.run8.team14.service.ReservationService;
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
@PreAuthorize("hasAuthority('Customer')")
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;
    private final BookingValidator bookingValidator;

    @GetMapping
    public ResponseEntity<List<ReservationHistoryResponse>> getReservations(Authentication authentication) {
        String userId = authentication.getName(); // Extract user's email (or ID)T

        List<ReservationHistoryResponse> responses = reservationService.getReservationsByUserId(userId);

        if (responses.isEmpty()) {
            return ResponseEntity.noContent().build(); // 204 No Content if no reservations
        }
        return ResponseEntity.ok(responses); // 200 OK with enriched reservation history responses
    }

    /**
     * DELETE API to cancel a reservation by its ID.
     *
     * @param id The ID of the reservation to cancel.
     * @param authentication The authentication object containing logged-in user's details.
     * @return Response indicating success or failure of the cancellation.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelReservation(@PathVariable String id, Authentication authentication) {
        if(authentication==null || !authentication.isAuthenticated()) throw new CustomExceptions.UnauthorizedAccessException("Invalid or missing authentication token");
        String userId = authentication.getName();

        // Attempt to cancel the reservation
        boolean isCancelled = reservationService.cancelReservation(id, userId);

        if (isCancelled) {
            return ResponseEntity.ok(createSuccessMessage("Reservation cancelled"));
        }

        return ResponseEntity.status(404).body(createErrorMessage("Reservation not found for given id"));
    }

    private Map<String, String> createSuccessMessage(String message) {
        return Map.of("message", message);
    }
    private Map<String, String> createErrorMessage(String message) {
        return Map.of("message", message);
    }

    @PreAuthorize("hasAuthority('Customer')")
    @PutMapping("/{id}")
    public ResponseEntity<BookingServiceResponse> editReservationByCustomer(
            @PathVariable String id,
            @RequestBody BookingServiceRequest request,
            Authentication authentication) {

        String userEmail = authentication.getName();

        // Validate booking request - will throw exceptions if invalid
        bookingValidator.validateBookingRequest(request);

        // Process the edit request
        BookingServiceResponse updatedReservation =
                reservationService.editReservationByCustomer(id, request, userEmail);

        return ResponseEntity.ok(updatedReservation);
    }

}