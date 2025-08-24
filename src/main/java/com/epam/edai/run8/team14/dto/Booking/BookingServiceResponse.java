package com.epam.edai.run8.team14.dto.Booking;

import com.epam.edai.run8.team14.model.Reservation;

import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;

import java.util.List;

@Data

@AllArgsConstructor

@NoArgsConstructor

public class BookingServiceResponse {

    private String id;

    private String status;

    private String locationAddress;

    private String date;

    private String timeSlot;

    private List<String> preOrder;

    private String guestNumber;

    private String feedbackId;

    public static BookingServiceResponse fromReservation(Reservation reservation) {

        BookingServiceResponse response = new BookingServiceResponse();

        response.setId(reservation.getId());

        response.setStatus(reservation.getStatus());

        response.setLocationAddress(reservation.getLocationAddress());

        response.setDate(reservation.getDate());

        response.setTimeSlot(reservation.getTimeSlot());

        response.setPreOrder(reservation.getPreOrder());

        response.setGuestNumber(String.valueOf(reservation.getNoOfGuests()));

        response.setFeedbackId(reservation.getFeedbackId());

        return response;

    }


}


