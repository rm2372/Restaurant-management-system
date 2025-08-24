package com.epam.edai.run8.team14.dto.Waiter;

import com.epam.edai.run8.team14.model.Reservation;

import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.RequiredArgsConstructor;


@Data

@AllArgsConstructor

@RequiredArgsConstructor

public class WaiterReservationServiceResponseDto {

    private String id;

    private String status;

    private String locationAddress;

    private String date;

    private String timeSlot;

    private String preOrder;

    private String tableNumber;

    private String guestNumber;

    private String feedbackId;

    private  String userInfo; // Information about the customer/visitor who booked the table

    public static WaiterReservationServiceResponseDto toBookingService(Reservation reservation, String locationAddress, String userInfo) {

        return new WaiterReservationServiceResponseDto(

                reservation.getId(),

                reservation.getStatus(),

                locationAddress,

                reservation.getDate(),

                reservation.getTimeSlot(),

                reservation.getPreOrder().toString(),

                reservation.getTableId(),

                String.valueOf(reservation.getNoOfGuests()),

                reservation.getFeedbackId(),

                userInfo

        );

    }

}
