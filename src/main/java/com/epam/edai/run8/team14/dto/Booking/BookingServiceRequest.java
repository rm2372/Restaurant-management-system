package com.epam.edai.run8.team14.dto.Booking;

import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;

import java.util.List;

@Data

@NoArgsConstructor

@AllArgsConstructor

public class BookingServiceRequest {

    private String capacity;

    private String locationId;

    private String tableNumber;

    private String date;

    private String guestsNumber;

    private String timeFrom;

    private String timeTo;

    private List<String> preOrder;

}

