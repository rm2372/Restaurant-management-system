package com.epam.edai.run8.team14.service;

import com.epam.edai.run8.team14.dto.Booking.AvailableTableResponse;
import com.epam.edai.run8.team14.dto.Booking.BookingServiceRequest;
import com.epam.edai.run8.team14.dto.Booking.BookingServiceResponse;
import com.epam.edai.run8.team14.dto.Booking.ReservationHistoryResponse;
import com.epam.edai.run8.team14.exception.CustomExceptions;
import com.epam.edai.run8.team14.model.Location;
import com.epam.edai.run8.team14.model.ResTable;
import com.epam.edai.run8.team14.model.Reservation;
import com.epam.edai.run8.team14.model.Waiter;
import com.epam.edai.run8.team14.repository.LocationRepository;
import com.epam.edai.run8.team14.repository.ReservationRepository;
import com.epam.edai.run8.team14.repository.WaiterRepository;
import com.epam.edai.run8.team14.service.Waiter.WaiterServiceForEdit;
import com.epam.edai.run8.team14.utils.TimeSlotUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class for managing reservation-related operations.
 */
@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final LocationRepository locationRepository;
    private final WaiterRepository waiterRepository;

    private final WaiterServiceForEdit waiterServiceForEdit;
    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;

    /**
     * Fetches all reservations for a specific customer by their user ID.
     *
     * @param userId Customer's User ID to filter reservations.
     * @return List of reservations for the given user ID.
     */
    public List<ReservationHistoryResponse> getReservationsByUserId(String userId) {

        // Step 1: Fetch all reservations from the repository
        List<Reservation> reservations = reservationRepository.findAll();

        //logger.debug("Filtering reservations for email={}", email);

        // Step 2: Filter reservations by user email
        List<ReservationHistoryResponse> history = reservations.stream()
                .filter(res -> res.getUserId() != null && res.getUserId().equalsIgnoreCase(userId))
                .map(res -> ReservationHistoryResponse.fromReservation(res, locationRepository, waiterRepository))
                .collect(Collectors.toList());


        //logger.info("Successfully fetched reservation history for email={}", email);
        return history;



}

/**
 * Fetches all reservations from the database.
 *
 * @return List of all reservations in the system.
 */
//    public List<Reservation> getAllReservations() {
//        return reservationRepository.findAll();
//    }

/**
 * Cancels a reservation by its ID if it belongs to the specified user.
 *
 * @param id The ID of the reservation to cancel.
 * @param userId The authenticated user's ID (email).
 * @return true if cancellation is successful, false otherwise.
 */
//public boolean cancelReservation(String id, String userId) {
//    // Look up the reservation by its ID
//    Reservation reservation = reservationRepository.findById(id);
//
//    // If reservation doesn't exist or doesn't belong to the user, deny cancellation
//    if (reservation == null || !reservation.getUserId().equals(userId)) {
//        return false;
//    }
//
//    // Update the reservation status to "Cancelled" and save it
//    reservation.setStatus("Cancelled");
//    reservationRepository.save(reservation);
//    return true;
//}

public boolean cancelReservation(String id, String userId) {
    // Look up the reservation by its ID
    Reservation reservation = reservationRepository.findById(id);

    // If reservation doesn't exist or doesn't belong to the user, deny cancellation
    if (reservation == null || !reservation.getUserId().equals(userId)) {
        return false;
    }

    // Update the reservation status to "Cancelled" and save it
    reservation.setStatus("Cancelled");
    waiterServiceForEdit.updateWaiterAssignmentsAfterCancelling(reservation);
    reservationRepository.save(reservation);
    return true;
}

    private static final Map<String, List<String>> TIME_SLOTS_MAP = Map.of(
            "slot1", List.of("10:30", "12:00"),
            "slot2", List.of("12:15", "13:45"),
            "slot3", List.of("14:00", "15:30"),
            "slot4", List.of("15:45", "17:15"),
            "slot5", List.of("17:30", "19:00"),
            "slot6", List.of("19:15", "20:45"),
            "slot7", List.of("21:00", "22:30")
    );


    public List<AvailableTableResponse> getAvailableTables(String locationId, String date, String time, Integer guests) {

        validateInputs(locationId, date, time, guests);

        LocalDate requestedDate = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE);

        LocalTime requestedTime = (time != null) ? LocalTime.parse(time, DateTimeFormatter.ofPattern("HH:mm")) : null;

        // Fetch location details

        DynamoDbTable<Location> locationTable = dynamoDbEnhancedClient.table("Location14", TableSchema.fromBean(Location.class));

        Location location = locationTable.getItem(Key.builder().partitionValue(locationId).build());

        if (location == null) {

            throw new IllegalArgumentException("sorry no location with this id available"); //sorry no location with this id available

        }

        Map<String, Map<String, Boolean>> tableSlotMap = getAvailableTableWithSlots(requestedDate, locationId, guests);

        List<AvailableTableResponse> responseList = new ArrayList<>();

        for (Map.Entry<String, Map<String, Boolean>> entry : tableSlotMap.entrySet()) {

            String tableId = entry.getKey();

            Map<String, Boolean> availableSlots = entry.getValue();

            // Filter slots based on the requested time

            if (requestedTime != null) {

                availableSlots.entrySet().removeIf(slot -> {

                    List<String> slotTime = TIME_SLOTS_MAP.get(slot.getKey());

                    LocalTime slotEndTime = LocalTime.parse(slotTime.get(0), DateTimeFormatter.ofPattern("HH:mm"));

                    return !slot.getValue() || slotEndTime.isBefore(requestedTime);

                });

            }

            if (availableSlots.isEmpty()) continue;

            // Fetch table data

            DynamoDbTable<ResTable> resTableTable = dynamoDbEnhancedClient.table("ResTable14", TableSchema.fromBean(ResTable.class));

            ResTable resTable = resTableTable.getItem(Key.builder().partitionValue(tableId).build());

            // Map slot keys to readable time ranges like "10:30 - 12:00" and SORT them

            List<String> readableSlots = availableSlots.keySet()

                    .stream()

                    .filter(key -> availableSlots.get(key)) // Include available slots

                    .map(key -> {

                        List<String> slotTime = TIME_SLOTS_MAP.get(key);

                        return slotTime.get(0) + " - " + slotTime.get(1); // Map to "start - end"

                    })

                    .sorted(Comparator.comparing(slot -> LocalTime.parse(slot.split(" - ")[0], DateTimeFormatter.ofPattern("HH:mm")))) // Sort by start time

                    .collect(Collectors.toList()); // Collect sorted slots

            // Add table details to the response

            responseList.add(new AvailableTableResponse(locationId, location.getAddress(), tableId, readableSlots, String.valueOf(resTable.getCapacity())));

        }

        responseList.sort(Comparator.comparing(AvailableTableResponse::getTableNumber)); // Sort tables by table number

        return responseList;

    }

    /**

     * Fetch table slots, excluding reserved ones.

     */

    private Map<String, Map<String, Boolean>> getAvailableTableWithSlots(LocalDate requestedDate, String locationId, Integer guests) {

        Map<String, Map<String, Boolean>> result = new HashMap<>();

        DynamoDbTable<Location> locationTable = dynamoDbEnhancedClient.table("Location14", TableSchema.fromBean(Location.class));

        Location location = locationTable.getItem(Key.builder().partitionValue(locationId).build());

        if (location == null) throw new IllegalArgumentException("Invalid location ID: " + locationId);

        List<String> tableIds = location.getTables();

        for (String tableId : tableIds) {

            result.put(tableId, getAvailableSlotsForTable(tableId, requestedDate, locationId));

        }

        result.entrySet().removeIf(entry -> {

            ResTable resTable = getResTable(entry.getKey());

            return resTable == null || resTable.getCapacity() < guests;

        });

        return result;

    }

    private Map<String, Boolean> getAvailableSlotsForTable(String tableId, LocalDate requestedDate, String locationId) {

        Map<String, Boolean> availableSlots = new HashMap<>(TIME_SLOTS_MAP.keySet().stream().collect(

                HashMap::new, (m, v) -> m.put(v, true), HashMap::putAll));

        for (int i = 1; i <= 7; i++) {

            String reservationId = requestedDate + locationId + tableId + "slot" + i;

            Reservation reservation = getReservationById(reservationId);

            if (reservation != null && "Reserved".equalsIgnoreCase(reservation.getStatus())) {

                availableSlots.put("slot" + i, false);

            }

        }

        return availableSlots;

    }

    private ResTable getResTable(String tableId) {

        DynamoDbTable<ResTable> resTableTable = dynamoDbEnhancedClient.table("ResTable14", TableSchema.fromBean(ResTable.class));

        return resTableTable.getItem(Key.builder().partitionValue(tableId).build());

    }

    private Reservation getReservationById(String reservationId) {

        DynamoDbTable<Reservation> reservationTable = dynamoDbEnhancedClient.table("Reservation14", TableSchema.fromBean(Reservation.class));

        return reservationTable.getItem(Key.builder().partitionValue(reservationId).build());

    }

    private void validateInputs(String locationId, String date, String time, Integer guests) {

        if (locationId == null || locationId.isBlank()) {

            throw new IllegalArgumentException("Location ID cannot be null or empty.");

        }

        if (date == null || date.isBlank() || !TimeSlotUtil.validateDateFormat(date)) {

            throw new IllegalArgumentException("Invalid date format"); // Invalid date format

        }

        LocalDate providedDate = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE);

        if (providedDate.isBefore(LocalDate.now())) {

            throw new IllegalArgumentException("Sorry, can't travel to the past!"); //Sorry, can't travel to the past

        }

        if (time != null && !TimeSlotUtil.validateTimeFormat(time)) {

            throw new IllegalArgumentException("Invalid time format. Use HH:mm.");

        }

        if (guests == null || guests <= 0) {

            throw new IllegalArgumentException("Invalid number of guests"); // Invalid number of guests

        }

    }
    public BookingServiceResponse editReservationByCustomer(
            String reservationId,
            BookingServiceRequest request,
            String userEmail) {

        // Get the existing reservation
        Reservation existingReservation = reservationRepository.findById(reservationId);
        if(existingReservation==null) throw new CustomExceptions.ResourceNotFoundException("Reservation not found with id: " + reservationId);

        // Verify that the reservation belongs to the customer
        if (!existingReservation.getUserId().equals(userEmail)) {
            throw new CustomExceptions.UnauthorizedAccessException("You are not authorized to edit this reservation");
        }

        // Preserve location - not allowed to be modified
        String locationId = existingReservation.getLocationAddress();
        if (request.getLocationId() != null && !request.getLocationId().equals(locationId)) {
            throw new CustomExceptions.InvalidRequestException("Location cannot be modified for an existing reservation");
        }

        // Set location ID in the request to ensure all validations pass
        request.setLocationId(locationId);

        // Make sure table number is present for validation
        if (request.getTableNumber() == null) {
            request.setTableNumber(existingReservation.getTableId());
        }

        // Make sure guests number is present for validation
        if (request.getGuestsNumber() == null) {
            request.setGuestsNumber(String.valueOf(existingReservation.getNoOfGuests()));
        }

        // Make sure date is present for validation
        if (request.getDate() == null) {
            request.setDate(existingReservation.getDate());
        }


        // Extract the current and new reservation details
        String currentDate = existingReservation.getDate();
        String currentTimeSlot = existingReservation.getTimeSlot();
        String currentTableId = existingReservation.getTableId();

        String newDate = request.getDate();
        String newTableId = request.getTableNumber();
        String newTimeSlot = currentTimeSlot;

        // Process time changes
        if (request.getTimeFrom() != null && request.getTimeTo() != null) {
            newTimeSlot = TimeSlotUtil.getSlotForStartTime(request.getTimeFrom());
            if (newTimeSlot == null) {
                throw new CustomExceptions.InvalidRequestException("Invalid start time. Ensure it matches available slot ranges");
            }
        }

        // Generate the new reservation ID
        String newReservationId = newDate + locationId + newTableId + newTimeSlot;

        // Check if new ID is different and if it already exists
        if (!newReservationId.equals(reservationId)) {
            Reservation conflictingReservation = reservationRepository.findById(newReservationId);
            if (conflictingReservation!=null && "Reserved".equalsIgnoreCase(conflictingReservation.getStatus())) {
                throw new CustomExceptions.SlotAlreadyReservedException("The table is already reserved for the requested time slot");
            }
        }

        // Process guest number changes
        int newGuestNumber = Integer.parseInt(request.getGuestsNumber());

        // Process pre-order changes
        List<String> newPreOrder = request.getPreOrder() != null ?
                request.getPreOrder().stream()
                        .filter(item -> item != null && !item.trim().isEmpty())
                        .collect(Collectors.toList()) :
                existingReservation.getPreOrder();

        // Find a waiter if date or time slot changed
        String waiterId = existingReservation.getWaiterId();
        if (!newDate.equals(currentDate) || !newTimeSlot.equals(currentTimeSlot)) {
            // Get start time from the new time slot
            String startTime = TimeSlotUtil.getStartTimeFromSlot(newTimeSlot);

            // Update the waiter assignment for the old reservation
            waiterServiceForEdit.updateWaiterAssignmentsAfterCancelling(existingReservation);

            // Find a new waiter
            Waiter newWaiter = waiterServiceForEdit.findLeastBusyWaiter(locationId, newDate, startTime);
            waiterServiceForEdit.updateWaiterReservations(newWaiter, newReservationId);
            waiterId = newWaiter.getEmailId();
        }

        // Create the updated reservation
        Reservation updatedReservation = new Reservation();
        updatedReservation.setId(newReservationId);
        updatedReservation.setUserId(userEmail);
        updatedReservation.setStatus("Reserved");
        updatedReservation.setLocationAddress(locationId);
        updatedReservation.setTableId(newTableId);
        updatedReservation.setDate(newDate);
        updatedReservation.setTimeSlot(newTimeSlot);
        updatedReservation.setPreOrder(newPreOrder);
        updatedReservation.setNoOfGuests(newGuestNumber);
        updatedReservation.setFeedbackId(existingReservation.getFeedbackId());
        updatedReservation.setBookedAt(existingReservation.getBookedAt());
        updatedReservation.setWaiterId(waiterId);
        updatedReservation.setBookedBy("CUSTOMER");
        updatedReservation.setBookedFor("CUSTOMER");

        // Delete old reservation and save new one
        reservationRepository.delete(existingReservation);
        reservationRepository.save(updatedReservation);

        // If the waiter changed, update their assignments
//        if (!waiterId.equals(existingReservation.getWaiterId())) {
//            Waiter newWaiter = waiterRepository.findById(waiterId)
//                    .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Waiter not found with id: "));
//            waiterServiceForEdit.updateWaiterReservations(newWaiter, newReservationId);
//        }

        return BookingServiceResponse.fromReservation(updatedReservation);
    }


    public BookingServiceResponse editReservationByWaiter(

            String reservationId,

            BookingServiceRequest request,

            String waiterEmail) {

        // Get the existing reservation

        Reservation existingReservation = reservationRepository.findById(reservationId);

        if(existingReservation==null) throw new CustomExceptions.ResourceNotFoundException("Reservation not found with id: " + reservationId);

        // Verify that the reservation is assigned to the waiter

        if (!existingReservation.getWaiterId().equals(waiterEmail)) {

            throw new CustomExceptions.UnauthorizedAccessException("You are not authorized to edit this reservation");

        }

        // Preserve location - not allowed to be modified

        String locationId = existingReservation.getLocationAddress();

        if (request.getLocationId() != null && !request.getLocationId().equals(locationId)) {

            throw new CustomExceptions.InvalidRequestException("Location cannot be modified for an existing reservation");

        }

        // Set location ID in the request to ensure all validations pass

        request.setLocationId(locationId);

        // Make sure table number is present for validation

        if (request.getTableNumber() == null) {

            request.setTableNumber(existingReservation.getTableId());

        }

        // Make sure guests number is present for validation

        if (request.getGuestsNumber() == null) {

            request.setGuestsNumber(String.valueOf(existingReservation.getNoOfGuests()));

        }

        // Make sure date is present for validation

        if (request.getDate() == null) {

            request.setDate(existingReservation.getDate());

        }


        // Extract the current and new reservation details

        String currentDate = existingReservation.getDate();

        String currentTimeSlot = existingReservation.getTimeSlot();

        String currentTableId = existingReservation.getTableId();

        String userId = existingReservation.getUserId();

        String newDate = request.getDate();

        String newTableId = request.getTableNumber();

        String newTimeSlot = currentTimeSlot;

        // Process time changes

        LocalDate newLocalDate=LocalDate.parse(newDate, DateTimeFormatter.ISO_DATE);

        LocalDate currentLocalDate=LocalDate.parse(currentDate, DateTimeFormatter.ISO_DATE);

        if(newLocalDate.isBefore(currentLocalDate)){

            throw new CustomExceptions.InvalidRequestException("Cannot prepone reservation");

        }

        if (request.getTimeFrom() != null && request.getTimeTo() != null) {

            newTimeSlot = TimeSlotUtil.getSlotForStartTime(request.getTimeFrom());

            if (newTimeSlot == null) {

                throw new CustomExceptions.InvalidRequestException("Invalid start time. Ensure it matches available slot ranges");

            }

        }

        // Generate the new reservation ID

        String newReservationId = newDate + locationId + newTableId + newTimeSlot;

        // Check if new ID is different and if it already exists

        if (!newReservationId.equals(reservationId)) {

            Reservation conflictingReservation = reservationRepository.findById(newReservationId);

            if (conflictingReservation!=null && "Reserved".equalsIgnoreCase(conflictingReservation.getStatus())) {

                throw new CustomExceptions.SlotAlreadyReservedException("The table is already reserved for the requested time slot");

            }

        }

        // Process guest number changes

        int newGuestNumber = Integer.parseInt(request.getGuestsNumber());

        // Process pre-order changes

        List<String> newPreOrder = request.getPreOrder() != null ?

                request.getPreOrder().stream()

                        .filter(item -> item != null && !item.trim().isEmpty())

                        .collect(Collectors.toList()) :

                existingReservation.getPreOrder();

        // Handle waiter reassignment

        String waiterId = existingReservation.getWaiterId();

        if (!newDate.equals(currentDate) || !newTimeSlot.equals(currentTimeSlot)) {

            // Get start time from the new time slot

            String startTime = TimeSlotUtil.getStartTimeFromSlot(newTimeSlot);

            // Update the waiter assignment for the old reservation

            waiterServiceForEdit.updateWaiterAssignmentsAfterCancelling(existingReservation);

            // Find a new waiter

            Waiter newWaiter = waiterServiceForEdit.findLeastBusyWaiter(locationId, newDate, startTime);
            waiterServiceForEdit.updateWaiterReservations(newWaiter, newReservationId);

            waiterId = newWaiter.getEmailId();

        }

        // Create the updated reservation

        Reservation updatedReservation = new Reservation();

        updatedReservation.setId(newReservationId);

        updatedReservation.setUserId(userId);

        updatedReservation.setStatus("Reserved");

        updatedReservation.setLocationAddress(locationId);

        updatedReservation.setTableId(newTableId);

        updatedReservation.setDate(newDate);

        updatedReservation.setTimeSlot(newTimeSlot);

        updatedReservation.setPreOrder(newPreOrder);

        updatedReservation.setNoOfGuests(newGuestNumber);

        updatedReservation.setFeedbackId(existingReservation.getFeedbackId());

        updatedReservation.setBookedAt(existingReservation.getBookedAt());

        updatedReservation.setWaiterId(waiterId);

        updatedReservation.setBookedBy(existingReservation.getBookedBy());

        updatedReservation.setBookedFor(existingReservation.getBookedFor());

        // Delete old reservation and save new one

        reservationRepository.delete(existingReservation);

        reservationRepository.save(updatedReservation);

        // If the waiter changed, update their assignments

//        if (!waiterId.equals(existingReservation.getWaiterId())) {
//
//            Waiter newWaiter = waiterRepository.findById(waiterId)
//
//                    .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Waiter not found with id: "));
//
//            waiterServiceForEdit.updateWaiterReservations(newWaiter, newReservationId);
//
//        }

        return BookingServiceResponse.fromReservation(updatedReservation);

    }




}