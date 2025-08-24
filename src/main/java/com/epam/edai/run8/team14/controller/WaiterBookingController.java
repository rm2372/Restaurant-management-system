package com.epam.edai.run8.team14.controller;
import com.epam.edai.run8.team14.dto.Waiter.WaiterGetReservationResponse;
import com.epam.edai.run8.team14.dto.Waiter.WaiterReservationServiceRequestDto;
import com.epam.edai.run8.team14.dto.Waiter.WaiterReservationServiceResponseDto;
import com.epam.edai.run8.team14.exception.CustomExceptions;
import com.epam.edai.run8.team14.model.User;
import com.epam.edai.run8.team14.service.Waiter.WaiterService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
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
public class WaiterBookingController {

    private static final Logger logger = LoggerFactory.getLogger(WaiterBookingController.class);

    private final WaiterService waiterReservationService;

    public WaiterBookingController(WaiterService waiterReservationService) {
        this.waiterReservationService = waiterReservationService;
    }


    @PreAuthorize("hasAuthority('Waiter')")
    @PostMapping("/bookings/waiter")
    public ResponseEntity<?> createBooking(@Valid @RequestBody WaiterReservationServiceRequestDto request,
                                           Authentication authentication) {
        try {
            if (!authentication.isAuthenticated()) {
                throw new CustomExceptions.UnauthorizedAccessException("Missing Authorization token");
            }

            // Extract user details from authentication
            Jwt jwt = (Jwt) authentication.getPrincipal();
            String email = jwt.getClaimAsString("sub");
            String role = jwt.getClaimAsString("scope");

            logger.info("Authenticated user: {}, Role: {}", email, role);

            // Create User object from the JWT claims
            User user = new User();
            user.setEmail(email);
            user.setRole(role);

            // Call service layer to handle the booking logic
            Map<String, Object> response = waiterReservationService.saveBooking(request, user);

            int statusCode = (Integer) response.get("statusCode");

            if (statusCode == 200) {
                WaiterReservationServiceResponseDto reservationResponse = (WaiterReservationServiceResponseDto) response.get("body");
                return ResponseEntity.ok(reservationResponse);
            }

            return ResponseEntity.status(statusCode).body(Map.of("message", response.get("message")));

        } catch (Exception e) {
            logger.error("Unexpected error occurred while creating booking: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Internal Server Error"));
        }
    }


    @PreAuthorize("hasAuthority('Waiter')") // Only waiters can access this endpoint
    @GetMapping("/waiter/reservations")
    public ResponseEntity<?> getAllReservations(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String time,
            @RequestParam(required = false) String tableNumber,
            Authentication authentication) {
        try {
            // Extract user details from the JWT via Authentication object
            Jwt jwt = (Jwt) authentication.getPrincipal();
            String waiterId = jwt.getClaimAsString("sub"); // Use the `sub` as the waiterId (email)
            logger.info("Fetching reservations for waiter: {}", waiterId);

            // Call the service to fetch reservations
            Map<String, Object> response = waiterReservationService.getAllReservations(waiterId, date, time, tableNumber);

            // Extract status code from the service response
            int statusCode = (Integer) response.get("statusCode");

            // Handle success (statusCode = 200) and format the list of reservations
            if (statusCode == 200) {
                List<WaiterGetReservationResponse> reservations =
                        (List<WaiterGetReservationResponse>) response.get("body");
                return ResponseEntity.ok(reservations);
            }

            // Handle errors or special cases (e.g., 404 or 400 status codes)
            String errorMessage = (String) response.get("message");
            return ResponseEntity.status(statusCode).body(Map.of("message", errorMessage));

        } catch (Exception e) {
            logger.error("Error retrieving reservations: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of("message", "Internal Server Error"));
        }
    }
    @PreAuthorize("hasAuthority('Waiter')")
    @DeleteMapping("/waiter/{id}")
    public ResponseEntity<Map<String, String>> cancelReservation(
            @PathVariable String id,
            Authentication authentication) {

        String userId = authentication.getName(); // Extract the logged-in user's email
        logger.info("User '{}' attempting to cancel reservation with ID '{}'", userId, id);

        try {
            // Call the service layer to cancel the reservation and get the result
            boolean isCancelled = waiterReservationService.cancelReservation(id, userId);

            if (isCancelled) {
                logger.info("Reservation with ID '{}' successfully cancelled by user '{}'", id, userId);
                return ResponseEntity.ok(createMessage("Reservation cancelled successfully"));
            }

            logger.warn("User '{}' is not authorized to cancel reservation with ID '{}'", userId, id);
            return ResponseEntity.status(403).body(createMessage("You are not authorized to cancel this reservation"));

        } catch (IllegalArgumentException e) {
            logger.error("Reservation cancellation failed: {}", e.getMessage());
            return ResponseEntity.status(404).body(createMessage(e.getMessage()));

        } catch (Exception e) {
            logger.error("Unexpected error occurred while cancelling reservation with ID '{}': {}", id, e.getMessage(), e);
            return ResponseEntity.status(500).body(createMessage("An unexpected error occurred. Please try again later"));
        }
    }

    private Map<String, String> createMessage(String message) {
        return Map.of("message", message);
    }
}