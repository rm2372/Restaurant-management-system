package com.epam.edp.demo;


//import com.epam.edai.run8.team14.dto.FeedbackRequest;

import com.epam.edai.run8.team14.dto.Feedback.FeedbackRequest;
import com.epam.edai.run8.team14.model.Feedback;

import com.epam.edai.run8.team14.model.Reservation;

import com.epam.edai.run8.team14.model.User;

import com.epam.edai.run8.team14.repository.FeedbackRepository;

import com.epam.edai.run8.team14.repository.ReservationRepository;

import com.epam.edai.run8.team14.repository.UserRepository;

import com.epam.edai.run8.team14.service.FeedbackService;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;

import org.mockito.InjectMocks;

import org.mockito.Mock;

import org.mockito.MockitoAnnotations;

import java.util.Map;

import java.util.Optional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.*;

public class FeedbackServiceTests {

    @InjectMocks

    private FeedbackService feedbackService;

    @Mock

    private FeedbackRepository feedbackRepository;

    @Mock

    private ReservationRepository reservationRepository;

    @Mock

    private UserRepository userRepository;

    @BeforeEach

    public void setUp() {

        MockitoAnnotations.openMocks(this); // Initialize mocks

    }

    // -----------------------------

    // TESTS FOR getFeedbackForReservation

    // -----------------------------

    @Test

    public void testGetFeedbackForReservation_Valid() {

        // Arrange

        String reservationId = "res123";

        String authenticatedEmail = "user@example.com";

        Reservation reservation = new Reservation();

        reservation.setId(reservationId);

        reservation.setUserId(authenticatedEmail);

        reservation.setFeedbackId("feedback123");

        Feedback cuisineFeedback = new Feedback();

        cuisineFeedback.setId("feedback123c");

        cuisineFeedback.setComment("Great cuisine!");

        cuisineFeedback.setRate(4.5);

        Feedback serviceFeedback = new Feedback();

        serviceFeedback.setId("feedback123s");

        serviceFeedback.setComment("Outstanding service!");

        serviceFeedback.setRate(5.0);

        when(reservationRepository.findById(reservationId)).thenReturn(reservation);

        when(feedbackRepository.findById("feedback123c")).thenReturn(cuisineFeedback);

        when(feedbackRepository.findById("feedback123s")).thenReturn(serviceFeedback);

        // Act

        Map<String, Object> result = feedbackService.getFeedbackForReservation(reservationId, authenticatedEmail);

        // Assert

        assertNotNull(result);

        assertEquals("Great cuisine!", result.get("cuisineComment"));

        assertEquals("Outstanding service!", result.get("serviceComment"));

        assertEquals("4.5", result.get("cuisineRating"));

        assertEquals("5.0", result.get("serviceRating"));

        verify(reservationRepository, times(1)).findById(reservationId);

        verify(feedbackRepository, times(1)).findById("feedback123c");

        verify(feedbackRepository, times(1)).findById("feedback123s");

    }

    @Test

    public void testGetFeedbackForReservation_InvalidReservation() {

        // Arrange

        String reservationId = "invalid_reservation";

        String authenticatedEmail = "user@example.com";

        when(reservationRepository.findById(reservationId)).thenReturn(null);

        // Act & Assert

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {

            feedbackService.getFeedbackForReservation(reservationId, authenticatedEmail);

        });

        assertEquals("Invalid Reservation Id", exception.getMessage());

        verify(reservationRepository, times(1)).findById(reservationId);

    }

    @Test

    public void testGetFeedbackForReservation_UnauthorizedUser() {

        // Arrange

        String reservationId = "res123";

        String authenticatedEmail = "user@example.com";

        Reservation reservation = new Reservation();

        reservation.setId(reservationId);

        reservation.setUserId("another_user@example.com"); // Different user

        when(reservationRepository.findById(reservationId)).thenReturn(reservation);

        // Act & Assert

        SecurityException exception = assertThrows(SecurityException.class, () -> {

            feedbackService.getFeedbackForReservation(reservationId, authenticatedEmail);

        });

        assertEquals("You are not authorized to access this reservation.", exception.getMessage());

        verify(reservationRepository, times(1)).findById(reservationId);

    }

    @Test

    public void testGetFeedbackForReservation_NoFeedback() {

        // Arrange

        String reservationId = "res123";

        String authenticatedEmail = "user@example.com";

        Reservation reservation = new Reservation();

        reservation.setId(reservationId);

        reservation.setUserId(authenticatedEmail);

        reservation.setFeedbackId(null); // No feedback

        when(reservationRepository.findById(reservationId)).thenReturn(reservation);

        // Act & Assert

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {

            feedbackService.getFeedbackForReservation(reservationId, authenticatedEmail);

        });

        assertEquals("No feedback available for this reservation.", exception.getMessage());

        verify(reservationRepository, times(1)).findById(reservationId);

    }



    @Test

    public void testSaveFeedback_Valid() {

        // Arrange

        FeedbackRequest feedbackRequest = new FeedbackRequest();

        feedbackRequest.setReservationId("res123");

        feedbackRequest.setCuisineRating("4");

        feedbackRequest.setCuisineComment("Great food!");

        feedbackRequest.setServiceRating("5");

        feedbackRequest.setServiceComment("Excellent service!");

        String authenticatedEmail = "user@example.com";

        Reservation reservation = new Reservation();

        reservation.setId("res123");

        reservation.setUserId(authenticatedEmail);

        reservation.setStatus("Completed");

        reservation.setFeedbackId(null); // No existing feedback ID

        User user = new User();

        user.setEmail(authenticatedEmail);

        user.setFirstName("John");

        user.setLastName("Doe");

        when(reservationRepository.findById("res123")).thenReturn(reservation);

        when(userRepository.findByEmail(authenticatedEmail)).thenReturn(user);

        // Act

        boolean isUpdated = feedbackService.saveFeedback(feedbackRequest, authenticatedEmail);

        // Assert

        assertFalse(isUpdated); // New feedback created

        verify(feedbackRepository, times(2)).save(any(Feedback.class)); // Two feedbacks (cuisine and service)

        verify(reservationRepository, times(1)).save(reservation);

    }
    @Test

    public void testSaveFeedback_InvalidReservation() {

        // Arrange

        FeedbackRequest feedbackRequest = new FeedbackRequest();

        feedbackRequest.setReservationId("invalid_reservation");

        feedbackRequest.setCuisineRating("4");

        feedbackRequest.setCuisineComment("Good food");

        String authenticatedEmail = "user@example.com";

        when(reservationRepository.findById("invalid_reservation")).thenReturn(null);

        // Act & Assert

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {

            feedbackService.saveFeedback(feedbackRequest, authenticatedEmail);

        });

        assertEquals("Reservation doesn't exist", exception.getMessage());

        verify(reservationRepository, times(1)).findById("invalid_reservation");

    }

    @Test

    public void testSaveFeedback_InvalidRatings() {

        // Arrange

        FeedbackRequest feedbackRequest = new FeedbackRequest();

        feedbackRequest.setReservationId("res123");

        feedbackRequest.setCuisineRating("6"); // Out of range rating

        feedbackRequest.setCuisineComment("Good food");

        String authenticatedEmail = "user@example.com";

        Reservation reservation = new Reservation();

        reservation.setId("res123");

        reservation.setUserId(authenticatedEmail);

        reservation.setStatus("Completed");

        User user = new User();

        user.setEmail(authenticatedEmail);

        user.setFirstName("John");

        user.setLastName("Doe");

        // Mock repository behavior

        when(reservationRepository.findById("res123")).thenReturn(reservation); // Mocked reservation exists

        when(userRepository.findByEmail(authenticatedEmail)).thenReturn(user); // Mocked user exists

        // Act & Assert

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {

            feedbackService.saveFeedback(feedbackRequest, authenticatedEmail);

        });

        assertEquals("Rating Should be within 1 to 5", exception.getMessage());

    }

    @Test

    public void testSaveFeedback_UnauthorizedUser() {

        // Arrange

        FeedbackRequest feedbackRequest = new FeedbackRequest();

        feedbackRequest.setReservationId("res123");

        feedbackRequest.setCuisineRating("3");

        String authenticatedEmail = "user@example.com";

        Reservation reservation = new Reservation();

        reservation.setId("res123");

        reservation.setUserId("another_user@example.com");

        when(reservationRepository.findById("res123")).thenReturn(reservation);

        // Act & Assert

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {

            feedbackService.saveFeedback(feedbackRequest, authenticatedEmail);

        });

        assertEquals("Unauthorized to make feedback", exception.getMessage());

    }

    @Test

    public void testSaveFeedback_InvalidState() {

        // Arrange

        FeedbackRequest feedbackRequest = new FeedbackRequest();

        feedbackRequest.setReservationId("res123");

        feedbackRequest.setCuisineRating("4");

        feedbackRequest.setCuisineComment("Good food");

        String authenticatedEmail = "user@example.com";

        Reservation reservation = new Reservation();

        reservation.setId("res123");

        reservation.setUserId(authenticatedEmail);

        reservation.setStatus("Cancelled"); // Invalid state for feedback

        when(reservationRepository.findById("res123")).thenReturn(reservation);

        // Act & Assert

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {

            feedbackService.saveFeedback(feedbackRequest, authenticatedEmail);

        });

        assertEquals("Feedback cannot be submitted for this reservation.", exception.getMessage());

    }

}

