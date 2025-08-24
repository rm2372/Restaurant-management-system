package com.epam.edai.run8.team14.dto.Waiter;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WaiterGetReservationResponse {
    private String id; // Reservation ID
    private String status;
    private String tableNumber;
    private String locationId;
    private String locationAddress;
    private String date;
    private String timeSlot;
    private List<String> preOrder; // Assuming "preOrder" is a list
    private String guestNumber;
    private String feedbackId;
    private String waiterName; // Full name of the waiter
    private String waiterId;
    private  String BookedFor;// add a field for username


}