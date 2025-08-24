package com.epam.edai.run8.team14.service;

import com.epam.edai.run8.team14.model.Feedback;

import com.epam.edai.run8.team14.dto.Feedback.FeedbackRequest;

import com.epam.edai.run8.team14.dto.Feedback.FeedbackResponse;

import com.epam.edai.run8.team14.model.Reservation;

import com.epam.edai.run8.team14.model.User;

import com.epam.edai.run8.team14.repository.FeedbackRepository;

import com.epam.edai.run8.team14.repository.ReservationRepository;

import com.epam.edai.run8.team14.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import java.util.Map;

import java.util.UUID;

@Service

@RequiredArgsConstructor

@Slf4j

public class FeedbackService {

    private final FeedbackRepository feedbackRepository;

    private final ReservationRepository reservationRepository;

    private final UserRepository userRepository;

    public Map<String, Object> getFeedbackForReservation(String reservationId, String authenticatedEmail) {

        log.info("Fetching reservation for ID [{}]...", reservationId);

        if (authenticatedEmail == null || authenticatedEmail.trim().isEmpty()) {

            log.error("Unauthenticated request detected. Bearer token may be invalid or missing.");

            throw new SecurityException("Authentication failed. Please provide a valid Bearer token.");

        }

        // Step 1: Validate reservation exists

        Reservation reservation = reservationRepository.findById(reservationId);

        if (reservation == null) {

            log.error("Reservation [{}] not found.", reservationId);

            throw new IllegalArgumentException("Invalid Reservation Id");

        }

        // Step 2: Validate user ownership

        if (!authenticatedEmail.equals(reservation.getUserId())) {

            log.error("Unauthorized access attempt by [{}] to reservation [{}].", authenticatedEmail, reservationId);

            throw new SecurityException("You are not authorized to access this reservation.");

        }

        // Step 3: Fetch feedback

        String feedbackId = reservation.getFeedbackId();

        if (feedbackId == null || feedbackId.isEmpty()) {

            log.warn("No feedback exists for reservation [{}].", reservationId);

            throw new IllegalArgumentException("No feedback available for this reservation.");

        }


        Feedback cuisineFeedback = feedbackRepository.findById(feedbackId + "c");

        Feedback serviceFeedback = feedbackRepository.findById(feedbackId + "s");

        log.info("Feedback retrieved successfully for reservation [{}].", reservationId);

        // Step 4: Return feedback as a response map

        return Map.of(

                "reservationId", reservationId,

                "cuisineComment", cuisineFeedback != null && cuisineFeedback.getComment() != null ? cuisineFeedback.getComment() : "",

                "serviceComment", serviceFeedback != null && serviceFeedback.getComment() != null ? serviceFeedback.getComment() : "",

                "cuisineRating", cuisineFeedback != null ? String.valueOf(cuisineFeedback.getRate()) : "",

                "serviceRating", serviceFeedback != null ? String.valueOf(serviceFeedback.getRate()) : ""

        );

    }

    public boolean saveFeedback(FeedbackRequest feedbackRequest, String authenticatedEmail) {

        log.info("Processing feedback for reservation [{}].", feedbackRequest.getReservationId());

        if (feedbackRequest.getReservationId() == null || feedbackRequest.getReservationId().isBlank()) {

            log.error("Reservation ID is missing or invalid.");

            throw new IllegalArgumentException("Missing field: reservationId");

        }

        // Step 1: Validate reservation

        Reservation reservation = reservationRepository.findById(feedbackRequest.getReservationId());

        if (reservation == null) {

            log.error("Reservation [{}] not found.", feedbackRequest.getReservationId());

            throw new IllegalArgumentException("Reservation doesn't exist");

        }

        // Step 2: Validate user ownership

        if (!authenticatedEmail.equals(reservation.getUserId())) {

            log.error("Unauthorized access attempt by [{}].", authenticatedEmail);

            throw new IllegalArgumentException("Unauthorized to make feedback");

        }

        // Step 3: Validate reservation state

        if ("Reserved".equalsIgnoreCase(reservation.getStatus()) || "Cancelled".equalsIgnoreCase(reservation.getStatus())) {

            log.warn("Cannot submit feedback for reservation [{}] in state [{}].", reservation.getId(), reservation.getStatus());

            throw new IllegalStateException("Feedback cannot be submitted for this reservation.");

        }

        User user = userRepository.findByEmail(authenticatedEmail); // Fetch user by email

        if (user == null) {

            log.error("User with email [{}] not found.", authenticatedEmail);

            throw new IllegalArgumentException("Invalid user.");

        }

        String userName = String.join(" ", user.getFirstName(), user.getLastName()); // Combine firstName and lastName

        log.info("Generated username: [{}]", userName);

        // Step 4: Validate ratings

        double cuisineRating = validateRating(feedbackRequest.getCuisineRating(), "Cuisine Rating");

        double serviceRating = validateRating(feedbackRequest.getServiceRating(), "Service Rating");

        // Step 5: Ensure at least one rating is provided

        if (cuisineRating == 0 && serviceRating == 0) {

            log.error("No valid ratings provided.");

            throw new IllegalArgumentException("Must provide ratings");

        }

        // Step 6: Generate feedback ID or use existing

        String feedbackId = reservation.getFeedbackId();

        boolean isUpdated = feedbackId != null && !feedbackId.isEmpty();

        if (!isUpdated) {

            feedbackId = UUID.randomUUID().toString();

            reservation.setFeedbackId(feedbackId);

        }

        // Step 7: Save feedback

        if (cuisineRating > 0) {

            Feedback cuisineFeedback = createFeedback(

                    feedbackId + "c",

                    "cuisine",

                    cuisineRating,

                    feedbackRequest.getCuisineComment(),

                    userName,

                    reservation.getLocationAddress()

            );

            feedbackRepository.save(cuisineFeedback);

        }

        if (serviceRating > 0) {

            Feedback serviceFeedback = createFeedback(

                    feedbackId + "s",

                    "service",

                    serviceRating,

                    feedbackRequest.getServiceComment(),

                    userName,

                    reservation.getLocationAddress()

            );

            feedbackRepository.save(serviceFeedback);

        }

        // Update reservation with feedback ID

        reservationRepository.save(reservation);

        log.info("Feedback {} for reservation [{}] successfully processed.", (isUpdated ? "updated" : "created"), feedbackRequest.getReservationId());

        return isUpdated;

    }

    private double validateRating(String ratingString, String ratingType) {

        // Handle empty/null rating

        if (ratingString == null || ratingString.isBlank()) {

            return 0; // No rating provided, this is allowed as long as another rating exists

        }

        try {

            double rating = Double.parseDouble(ratingString);

            if (rating < 1 || rating > 5) {

                throw new IllegalArgumentException("Rating Should be within 1 to 5");

            }

            return rating;

        } catch (NumberFormatException e) {

            log.error("Invalid {} value: [{}].", ratingType, ratingString);

            throw new IllegalArgumentException("Invalid " + ratingType );

        }

    }

    private Feedback createFeedback(String id, String type, double rating, String comment, String userName, String locationId) {

        return new Feedback(id, locationId, type, rating, comment, userName, "https://img.freepik.com/free-vector/blue-circle-with-white-user_78370-4707.jpg?t=st=1744558527~exp=1744562127~hmac=11f647c670b4339fcee890e8eda99e5e408e7c1c0e27b228ba7d8f2e70645a67&w=900", LocalDateTime.now().toString());

    }

    private FeedbackResponse toFeedbacksResponse(Feedback feedback) {

        return new FeedbackResponse(

                feedback.getId(),

                feedback.getLocationId(),

                feedback.getType(),

                feedback.getRate(),

                feedback.getComment() != null ? feedback.getComment() : "No comment provided",

                feedback.getUserName() != null ? feedback.getUserName() : "Anonymous",

                feedback.getUserAvatarUrl(),

                feedback.getDate()

        );

    }

}

