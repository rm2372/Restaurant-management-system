package com.epam.edai.run8.team14.dto.Booking;

import com.epam.edai.run8.team14.model.Reservation;
import com.epam.edai.run8.team14.repository.LocationRepository;
import com.epam.edai.run8.team14.repository.WaiterRepository;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationHistoryResponse {

    // Fields of ReservationHistoryResponse
    private String id;
    private String status;
    private String tableNumber;
    private String locationId;
    private String locationAddress;
    private String date;
    private String timeSlot;
    private String preOrder;
    private String guestNumber;
    private String feedbackId;
    private String waiterName;
    private String waiterId;


    private static String serializePreOrderAsString(List<String> preOrder) {
        if (preOrder == null || preOrder.isEmpty()) {
            return "[]"; // Return an empty array-like string
        }
        // Join elements into a single string, comma-separated, without quotes
        return "[" + String.join(", ", preOrder) + "]";
    }

    /**
     * Converts a single Reservation object into a ReservationHistoryResponse object.
     *
     * @param reservation        The reservation object
     * @param locationRepository The repository to fetch location details
     * @param waiterRepository   The repository to fetch waiter details
     * @return A single ReservationHistoryResponse object
     */
    public static ReservationHistoryResponse fromReservation(
            Reservation reservation, LocationRepository locationRepository, WaiterRepository waiterRepository) {

        // Initialize location-related fields
        String locationId = reservation.getLocationAddress(); // 'locationId' corresponds to the address stored in Reservation
        String locationAddress = locationRepository.findById(locationId)
                .getAddress();

        // Initialize waiter-related fields
        String waiterId = reservation.getWaiterId(); // Fetch directly from Reservation
        String waiterName = waiterRepository.findById(waiterId)
                .map(waiter -> waiter.getFirstName() + " " + waiter.getLastName()) // Combine first and last names
                .orElse("Unknown Waiter"); // Default value if waiter is not found

        // Construct and return the response object
        return ReservationHistoryResponse.builder()
                .id(reservation.getId())
                .status(reservation.getStatus())
                .tableNumber(reservation.getTableId())
                .locationId(locationId)
                .locationAddress(locationAddress)
                .date(reservation.getDate())
                .timeSlot(resolveTimeSlot(reservation.getTimeSlot()))
                .preOrder(serializePreOrderAsString(reservation.getPreOrder()))
                .guestNumber(reservation.getNoOfGuests() != null ? reservation.getNoOfGuests().toString() : "0")
                .feedbackId(reservation.getFeedbackId())
                .waiterId(waiterId)
                .waiterName(waiterName)
                .build();
    }

    /**
     * Resolves the time slot from the raw slot ID.
     *
     * @param timeSlot The raw time slot value.
     * @return A readable time slot string (e.g., "10:30-12:00").
     */
    private static String resolveTimeSlot(String timeSlot) {
        Map<String, List<String>> TIME_SLOT_MAP = Map.of(
                "slot1", List.of("10:30", "12:00"),
                "slot2", List.of("12:15", "13:45"),
                "slot3", List.of("14:00", "15:30"),
                "slot4", List.of("15:45", "17:15"),
                "slot5", List.of("17:30", "19:00"),
                "slot6", List.of("19:15", "20:45"),
                "slot7", List.of("21:00", "22:30")
        );

        return TIME_SLOT_MAP.containsKey(timeSlot)
                ? TIME_SLOT_MAP.get(timeSlot).get(0) + " - " + TIME_SLOT_MAP.get(timeSlot).get(1)
                : "Time Slot Missing";
    }

    /**
     * Converts a List of Reservation objects into a List of ReservationHistoryResponse objects.
     * Resolves additional details for each reservation from Location and Waiter tables.
     *
     * @param reservations       List of reservations to convert
     * @param locationRepository The repository to fetch location details
     * @param waiterRepository   The repository to fetch waiter details
     * @return A list of ReservationHistoryResponse objects
     */
    public static List<ReservationHistoryResponse> fromReservations(
            List<Reservation> reservations, LocationRepository locationRepository, WaiterRepository waiterRepository) {

        return reservations.stream()
                .map(reservation -> fromReservation(reservation, locationRepository, waiterRepository))
                .toList();
    }
}