package com.epam.edp.demo;


import com.epam.edai.run8.team14.controller.FeedbackController;

//import com.epam.edai.run8.team14.dto.FeedbackRequest;

import com.epam.edai.run8.team14.dto.Feedback.FeedbackRequest;
import com.epam.edai.run8.team14.service.FeedbackService;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;

import org.mockito.InjectMocks;

import org.mockito.Mock;

import org.mockito.MockitoAnnotations;

import org.springframework.security.core.Authentication;

import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.*;

public class FeedbackControllerTests {

    @InjectMocks

    private FeedbackController feedbackController;

    @Mock

    private FeedbackService feedbackService;

    @Mock

    private Authentication authentication; // Mocking Authentication interface

    @Mock

    private Jwt jwt; // Mocking Jwt

    @BeforeEach

    public void setUp() {

        MockitoAnnotations.openMocks(this); // Initialize mocks

        // Mock Jwt behavior

        when(jwt.getClaims()).thenReturn(Map.of("email", "user@example.com")); // Simulate claims with email

    }

    // -----------------------------

    // TESTS FOR getFeedbackByReservationId

    // -----------------------------

    @Test

    public void testGetFeedbackByReservationId_Valid() {

        // Arrange

        String reservationId = "res123";

        String authenticatedEmail = "user@example.com";

        Map<String, Object> feedback = Map.of(

                "reservationId", reservationId,

                "cuisineComment", "Great cuisine!",

                "serviceComment", "Excellent service!",

                "cuisineRating", "4.5",

                "serviceRating", "5.0"

        );

        // Mocking behavior of Authentication and the service

        when(authentication.getName()).thenReturn(authenticatedEmail);

        when(feedbackService.getFeedbackForReservation(reservationId, authenticatedEmail)).thenReturn(feedback);

        // Act

        ResponseEntity<?> response = feedbackController.getFeedbackByReservationId(reservationId, authentication);

        // Assert

        assertNotNull(response);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertEquals(feedback, response.getBody());

        verify(feedbackService, times(1)).getFeedbackForReservation(reservationId, authenticatedEmail);

    }

    @Test

    public void testGetFeedbackByReservationId_InvalidReservation() {

        // Arrange

        String reservationId = "invalid_reservation";

        String authenticatedEmail = "user@example.com";

        // Mocking behavior of Authentication and the service

        when(authentication.getName()).thenReturn(authenticatedEmail);

        when(feedbackService.getFeedbackForReservation(reservationId, authenticatedEmail))

                .thenThrow(new IllegalArgumentException("Invalid Reservation Id"));

        // Act

        ResponseEntity<?> response = feedbackController.getFeedbackByReservationId(reservationId, authentication);

        // Assert

        assertNotNull(response);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        assertEquals(Map.of("message", "Invalid Reservation Id"), response.getBody());

        verify(feedbackService, times(1)).getFeedbackForReservation(reservationId, authenticatedEmail);

    }

    @Test

    public void testGetFeedbackByReservationId_UnauthorizedUser() {

        // Arrange

        String reservationId = "res123";

        String authenticatedEmail = "unauthorized@example.com";

        // Mocking behavior of Authentication and the service

        when(authentication.getName()).thenReturn(authenticatedEmail);

        when(feedbackService.getFeedbackForReservation(reservationId, authenticatedEmail))

                .thenThrow(new SecurityException("You are not authorized to access this reservation."));

        // Act

        ResponseEntity<?> response = feedbackController.getFeedbackByReservationId(reservationId, authentication);

        // Assert

        assertNotNull(response);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());

        assertEquals(Map.of("message", "You are not authorized to access this reservation."), response.getBody());

        verify(feedbackService, times(1)).getFeedbackForReservation(reservationId, authenticatedEmail);

    }

    // -----------------------------

    // TESTS FOR saveFeedback

    // -----------------------------

    @Test

    public void testSaveFeedback_Valid() {

        // Arrange

        FeedbackRequest feedbackRequest = new FeedbackRequest(

                "Great cuisine",

                "5",

                "res123",

                "Excellent service",

                "4"

        );

        String authenticatedEmail = "user@example.com";

        // Mocking behavior of Authentication

        when(authentication.getName()).thenReturn(authenticatedEmail);

        when(authentication.getPrincipal()).thenReturn(jwt); // Mocking Authentication.getPrincipal()

        when(feedbackService.saveFeedback(feedbackRequest, authenticatedEmail)).thenReturn(false); // New feedback created

        // Act

        ResponseEntity<?> response = feedbackController.saveFeedback(feedbackRequest, authentication);

        // Assert

        assertNotNull(response);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        assertEquals(Map.of("message", "Feedback successfully created"), response.getBody());

        verify(feedbackService, times(1)).saveFeedback(feedbackRequest, authenticatedEmail);

    }

    @Test

    public void testSaveFeedback_InvalidRequest() {

        // Arrange

        FeedbackRequest feedbackRequest = new FeedbackRequest(

                null,

                "5",

                null,

                "Excellent service",

                "4"

        );

        String authenticatedEmail = "user@example.com";

        // Mocking behavior of Authentication

        when(authentication.getName()).thenReturn(authenticatedEmail);

        when(authentication.getPrincipal()).thenReturn(jwt); // Mock Authentication.getPrincipal()

        when(feedbackService.saveFeedback(feedbackRequest, authenticatedEmail))

                .thenThrow(new IllegalArgumentException("Invalid request"));

        // Act

        ResponseEntity<?> response = feedbackController.saveFeedback(feedbackRequest, authentication);

        // Assert

        assertNotNull(response);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        assertEquals(Map.of("message", "Invalid request"), response.getBody());

        verify(feedbackService, times(1)).saveFeedback(feedbackRequest, authenticatedEmail);

    }

    @Test

    public void testSaveFeedback_UnauthorizedUser() {

        // Arrange

        FeedbackRequest feedbackRequest = new FeedbackRequest(

                "Great cuisine",

                "5",

                "res123",

                "Excellent service",

                "4"

        );

        String authenticatedEmail = "unauthorized@example.com";

        // Mocking behavior of Authentication

        when(authentication.getName()).thenReturn(authenticatedEmail);

        when(authentication.getPrincipal()).thenReturn(jwt); // Mock Authentication.getPrincipal()

        when(feedbackService.saveFeedback(feedbackRequest, authenticatedEmail))

                .thenThrow(new SecurityException("Unauthorized user"));

        // Act

        ResponseEntity<?> response = feedbackController.saveFeedback(feedbackRequest, authentication);

        // Assert

        assertNotNull(response);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());

        assertEquals(Map.of("message", "Unauthorized user"), response.getBody());

        verify(feedbackService, times(1)).saveFeedback(feedbackRequest, authenticatedEmail);

    }

}
