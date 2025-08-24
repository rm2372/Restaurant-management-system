package com.epam.edai.run8.team14.controller;

import com.epam.edai.run8.team14.dto.Feedback.FeedbackRequest;

import com.epam.edai.run8.team14.service.FeedbackService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.security.core.Authentication;

import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.*;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;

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
@RequestMapping("/feedbacks")

@RequiredArgsConstructor

public class FeedbackController {

    private static final Logger log = LoggerFactory.getLogger(FeedbackController.class);

    private final FeedbackService feedbackService;

    /**

     * GET `/feedbacks/{reservationId}`:

     * Fetch feedback for a reservation with the given ID (only for authorized users).

     *

     * @param reservationId Reservation ID to fetch feedback for.

     * @param authentication Spring Security authentication.

     * @return JSON response with feedback details or appropriate error messages.

     */

    @GetMapping("/{reservationId}")

    @PreAuthorize("hasAuthority('Customer')")

    public ResponseEntity<?> getFeedbackByReservationId(

            @PathVariable String reservationId,

            Authentication authentication

    ) {

        try {

            // Fetch authenticated user's email

            String authenticatedEmail = authentication.getName();

            // Retrieve feedback

            Map<String, Object> feedback = feedbackService.getFeedbackForReservation(reservationId, authenticatedEmail);

            return ResponseEntity.ok(feedback); // Return 200 OK with feedback

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(createErrorMessage(e.getMessage())); // 404 Not Found

        } catch (SecurityException e) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(createErrorMessage(e.getMessage())); // 403 Forbidden

        }

    }

    /**

     * POST `/feedbacks`:

     * Save or update feedback for a reservation.

     *

     * @param feedbackRequest Feedback data from the request body.

     * @param authentication Spring Security authentication.

     * @return JSON response with success messages or appropriate error messages.

     */

    @PostMapping

    @PreAuthorize("hasAuthority('Customer')")

    public ResponseEntity<?> saveFeedback(

            @RequestBody FeedbackRequest feedbackRequest,

            Authentication authentication

    ) {

        try {

            Jwt jwt = (Jwt) authentication.getPrincipal();

            log.info("JWT Claims: {}", jwt.getClaims());

            // Extract authenticated user's details

            String authenticatedEmail = authentication.getName();

            //String userName = authentication.getPrincipal().toString();

            // Save or update feedback

            boolean isUpdated = feedbackService.saveFeedback(feedbackRequest, authenticatedEmail);

            // Return 201 Created for new feedback, 200 OK for updates

            if (isUpdated) {

                return ResponseEntity.ok(createSuccessMessage("Feedback updated successfully"));

            } else {

                return ResponseEntity.status(HttpStatus.CREATED).body(createSuccessMessage("Feedback successfully created"));

            }

        } catch (IllegalArgumentException e) {

            // Handle 400: Invalid requests (e.g., invalid ratings, missing data)

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(createErrorMessage(e.getMessage()));

        } catch (SecurityException e) {

            // Handle 403: Unauthorized access

            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(createErrorMessage(e.getMessage()));

        } catch (IllegalStateException e) {

            // Handle 400: Invalid state (e.g., feedback not allowed for Reserved/Cancelled states)

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(createErrorMessage(e.getMessage()));

        }

    }

    // Utility methods (simplified for cleaner structure)

    private Map<String, String> createSuccessMessage(String message) {

        return Map.of("message", message);

    }

    private Map<String, String> createErrorMessage(String message) {

        return Map.of("message", message);

    }

}
