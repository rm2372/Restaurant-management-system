package com.epam.edai.run8.team14.dto.Feedback;


import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;

@Data

@NoArgsConstructor

@AllArgsConstructor

public class FeedbackRequest {

    private String cuisineComment;

    private String cuisineRating;

    private String reservationId;

    private String serviceComment;

    private String serviceRating;


}

