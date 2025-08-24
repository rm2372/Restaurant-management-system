package com.epam.edai.run8.team14.service.Waiter;
import com.epam.edai.run8.team14.dto.Waiter.WaiterGetReservationResponse;
import com.epam.edai.run8.team14.dto.Waiter.WaiterReservationServiceRequestDto;
import com.epam.edai.run8.team14.dto.Waiter.WaiterReservationServiceResponseDto;
import com.epam.edai.run8.team14.exception.CustomExceptions;
import com.epam.edai.run8.team14.model.*;
import com.epam.edai.run8.team14.repository.UserRepository;
import com.epam.edai.run8.team14.repository.WaiterRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class WaiterService {

    private static final Logger logger = LoggerFactory.getLogger(WaiterService.class);
    private final UserRepository userRepository;
    private final WaiterRepository waiterRepository;

    // Define the time slots for reservations
    public static final Map<String, List<String>> TIME_SLOT_MAP = Map.of(
            "slot1", List.of("10:30", "12:00"),
            "slot2", List.of("12:15", "13:45"),
            "slot3", List.of("14:00", "15:30"),
            "slot4", List.of("15:45", "17:15"),
            "slot5", List.of("17:30", "19:00"),
            "slot6", List.of("19:15", "20:45"),
            "slot7", List.of("21:00", "22:30")
    );

    private static final Set<String> TIME_POINTS = new HashSet<>();

    static {
        TIME_SLOT_MAP.values().forEach(TIME_POINTS::addAll);
    }

    @Autowired
    public WaiterService(WaiterRepository waiterRepository, UserRepository repository) {
        this.waiterRepository = waiterRepository;
        this.userRepository = repository;
    }

    public Map<String, Object> getAllReservations(String waiterId, String date, String time, String table) {
        try {
            // Fetch the waiter by ID
            System.out.println("Fetching waiter by ID: " + waiterId);
            Optional<Waiter> waiterOptional = waiterRepository.findWaiterById(waiterId);

            if (waiterOptional.isEmpty()) {
                return Map.of(
                        "statusCode", 404,
                        "message", "No waiter exists with this email ID"
                );
            }

            Waiter waiter = waiterOptional.get();
            String locationId = waiter.getLocationId();

            // Validate location
            Optional<Location> locationOptional = waiterRepository.findLocationById(locationId);
            if (locationOptional.isEmpty()) {
                return Map.of(
                        "statusCode", 400,
                        "message", "Invalid 'locationId' Location does not exist"
                );
            }

            // Get reservation IDs from the waiter
            List<String> reservationIdsWithoutFilters = waiter.getReservationIds();

            // Handle case when all query parameters are null
            if (date == null && time == null && table == null) {
                // Fetch all reservations for the waiter
                List<Reservation> allReservations = reservationIdsWithoutFilters.stream()
                        .map(waiterRepository::findReservationById)
                        .flatMap(Optional::stream)
                        .collect(Collectors.toList());

                if (allReservations.isEmpty()) {
                    return Map.of(
                            "statusCode", 204,
                            "message", "No reservations found"
                    );
                }

                // Convert reservations to response format
                List<WaiterGetReservationResponse> response = toWaiterReservationResponse(allReservations);

                return Map.of(
                        "statusCode", 200,
                        "body", response
                );
            }

            // Validate and parse date
            LocalDate localDate;
            try {
                localDate = LocalDate.parse(date);
            } catch (DateTimeParseException e) {
                return Map.of(
                        "statusCode", 400,
                        "message", "Date format is not correct"
                );
            }

            if (LocalDate.now().isAfter(localDate)) {
                return Map.of(
                        "statusCode", 400,
                        "message", "Cannot travel in the past"
                );
            }

            // Validate and parse time
            LocalTime localTime;
            try {
                localTime = LocalTime.parse(time);
            } catch (DateTimeParseException e) {
                return Map.of(
                        "statusCode", 400,
                        "message", "Invalid time format"
                );
            }

            ZonedDateTime now = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"));
            LocalTime currentTime = now.toLocalTime().withSecond(0).withNano(0);

            if (localDate.isEqual(LocalDate.now()) && currentTime.isAfter(localTime)) {
                return Map.of(
                        "statusCode", 400,
                        "message", "Cannot check for previous slots"
                );
            }

            // Determine future slots based on the time
            List<String> futureSlots = TIME_SLOT_MAP.entrySet().stream()
                    .filter(entry -> LocalTime.parse(entry.getValue().get(0)).equals(localTime) || LocalTime.parse(entry.getValue().get(0)).isAfter(localTime))
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

            if (futureSlots.isEmpty()) {
                return Map.of(
                        "statusCode", 204,
                        "message", "No slots available after the given time"
                );
            }

            // Retrieve matching reservations
            List<Reservation> matchingReservations = new ArrayList<>();

            if ("Any Table".equalsIgnoreCase(table)) {
                // Fetch reservations across all tables for a future date
                for (String resId : reservationIdsWithoutFilters) {
                    Optional<Reservation> reservationOptional = waiterRepository.findReservationById(resId);

                    if (reservationOptional.isPresent()) {
                        Reservation reservation = reservationOptional.get();
                        if (reservation.getDate().equals(date)
                                && futureSlots.contains(reservation.getTimeSlot())
                                && "Reserved".equalsIgnoreCase(reservation.getStatus())) {
                            matchingReservations.add(reservation);
                        }
                    }
                }
            } else {
                // Validate table ID and fetch reservations specific to a table
                Location location = locationOptional.get();
                if (!location.getTables().contains(table)) {
                    return Map.of(
                            "statusCode", 400,
                            "message", "This table doesn't belong to the location"
                    );
                }

                for (String slot : futureSlots) {
                    String reservationId = date + location.getId() + table + slot;
                    Optional<Reservation> reservationOptional = waiterRepository.findReservationById(reservationId);

                    if (reservationOptional.isPresent()) {
                        Reservation reservation = reservationOptional.get();
                        if ("Reserved".equalsIgnoreCase(reservation.getStatus())) {
                            matchingReservations.add(reservation);
                        }
                    }
                }
            }

            // If no matching reservations are found
            if (matchingReservations.isEmpty()) {
                return Map.of(
                        "statusCode", 204,
                        "message", "No reservations exist"
                );
            }

            // Convert reservations to response format
            List<WaiterGetReservationResponse> response = toWaiterReservationResponse(matchingReservations);
            return Map.of(
                    "statusCode", 200,
                    "body", response
            );

        } catch (Exception e) {
            System.out.println("Exception occurred: " + e.getMessage());
            e.printStackTrace();
            return Map.of(
                    "statusCode", 500,
                    "message", "Error retrieving reservations"
            );
        }
    }



    public List<WaiterGetReservationResponse> toWaiterReservationResponse(List<Reservation> reservations) {
        List<WaiterGetReservationResponse> result = new ArrayList<>();

        for (Reservation reservation : reservations) {
            WaiterGetReservationResponse waiterReservationResponse = new WaiterGetReservationResponse();

            try {
                // Map location details
                String locationAddress = getLocationAddress(reservation.getLocationAddress());
                waiterReservationResponse.setLocationAddress(locationAddress);

                // Map slot timing
                String slotTime = convertToSlotTimings(reservation.getTimeSlot());
                waiterReservationResponse.setTimeSlot(slotTime);



                // Map other reservation details
                String bookedFor;
                try {
                    // Attempt to fetch full name for registered customer
                    bookedFor = userRepository.getFullNameByEmail(reservation.getUserId());
                    if (bookedFor == null || bookedFor.isEmpty()) {
                        bookedFor = "Visitor";
                    }
                } catch (Exception ex) {
                    // If userId not found, assume visitor
                    bookedFor = "Visitor";
                }
                waiterReservationResponse.setBookedFor(bookedFor);


//                waiterReservationResponse.setBookedFor(userRepository.getFullNameByEmail(reservation.getUserId()));
                waiterReservationResponse.setFeedbackId(reservation.getFeedbackId());
                waiterReservationResponse.setPreOrder(reservation.getPreOrder());
                waiterReservationResponse.setStatus(reservation.getStatus());
                waiterReservationResponse.setWaiterId(reservation.getWaiterId());
                waiterReservationResponse.setLocationId(reservation.getLocationAddress());
                waiterReservationResponse.setDate(reservation.getDate());
                waiterReservationResponse.setGuestNumber(String.valueOf(reservation.getNoOfGuests()));
//
                waiterReservationResponse.setTableNumber(reservation.getTableId());
                waiterReservationResponse.setId(reservation.getId());

                String waiterName = getWaiterName(reservation.getWaiterId());
                waiterReservationResponse.setWaiterName(waiterName);
                // Handle user details


                // Add the response to the result list
                result.add(waiterReservationResponse);

            } catch (Exception e) {
                // Log the error and continue processing the remaining items
                logger.error("Error occurred while processing reservation ID: {}", reservation.getId(), e);
            }
        }

        return result;
    }

    private String getWaiterName(String waiterId) {
        try {
            logger.info("Fetching waiter details for ID: {}", waiterId);

            // Fetch the waiter details using waiterRepository or userRepository
            Optional<User> waiterOptional = userRepository.findByOptionalEmail(waiterId); // Assuming User represents Waiter
            if (waiterOptional.isPresent()) {
                User waiter = waiterOptional.get();
                return waiter.getFirstName() + " " + waiter.getLastName(); // Combine first and last name
            } else {
                logger.warn("Waiter not found for waiterId: {}", waiterId);
            }
            return "Unknown Waiter"; // Fallback if waiter details are not found

        } catch (Exception e) {
            logger.error("Error fetching waiter details for waiterId: {}", waiterId, e);
            return "Unknown Waiter";
        }
    }
    private String getLocationAddress(String locationId) {
        try {
            logger.info("Fetching location address for ID: {}", locationId);

            Optional<Location> locationOptional = waiterRepository.findLocationById(locationId);
            return locationOptional.map(Location::getAddress).orElse("Unknown Address");

        } catch (Exception e) {
            logger.error("Error fetching location address for ID: {}", locationId, e);
            return "Unknown Address"; // Fallback
        }
    }
    private String getUserDetails(String userId) {
        try {
            if ("visitor".equalsIgnoreCase(userId)) {
                return "Visitor";
            }

            logger.info("Fetching user details for ID: {}", userId);
            Optional<User> userOptional = userRepository.findByOptionalEmail(userId);

            if (userOptional.isPresent()) {
                User user = userOptional.get();
                return user.getFirstName() + " " + user.getLastName();
            }
            return "Unknown User";

        } catch (Exception e) {
            logger.error("Error fetching user details for ID: {}", userId, e);
            return "Unknown User";
        }
    }

    private String convertToSlotTimings(String timeSlot) {
        try {
            logger.info("Fetching slot timing for slot: {}", timeSlot);

            // Assuming TIME_SLOT_MAP contains predefined mappings of slot IDs to timing ranges
            List<String> timings = TIME_SLOT_MAP.getOrDefault(timeSlot, List.of("Unknown Slot"));

            return String.join(" - ", timings);

        } catch (Exception e) {
            logger.error("Error fetching slot timings for slot: {}", timeSlot, e);
            return "Unknown Slot";
        }
    }

    private boolean validTableId(String tableId) {
        Optional<ResTable> tableOptional = waiterRepository.findResTableById(tableId);
        if(tableOptional.isEmpty() || tableId ==null){
            return false;
        }
        return true;
    }

    public boolean locationHasTable(String locationId, String tableId) {
        Optional<Location> locationOptional = waiterRepository.findLocationById(locationId);
        return locationOptional.isPresent() && locationOptional.get().getTables().contains(tableId);
    }


    public boolean isBookingTimeValid(String requestDateStr, String startTimeStr, String endTimeStr) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        LocalDate requestDate = LocalDate.parse(requestDateStr);

        LocalDate today = LocalDate.now();

        LocalTime slotStart = LocalTime.parse(startTimeStr, formatter);

        return requestDate.isAfter(today) || (requestDate.equals(today) && LocalTime.now().isBefore(slotStart));

    }


    public boolean tableHasCapacity(String tableId, int guests) {
        System.out.println("Inside table capacity check");
        Optional<ResTable> tableOptional = waiterRepository.findResTableById(tableId);


        if (tableOptional.isPresent()) {
            ResTable table = tableOptional.get();
            System.out.println("Found table, checking capacity...");
            return table.getCapacity() >= guests;
        }
        return false; // Table not found or insufficient capacity
    }

    /**
     * Validates if the time range (slot) is valid for booking.
     */
    private boolean isTimeRangeValid(LocalDate bookingDate, String start, String end) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        LocalTime endTime = LocalTime.parse(end, formatter);

        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"));

        return !LocalDate.now().equals(bookingDate) || !endTime.isBefore(now.toLocalTime());

    }

    /**
     * Checks if start time is after end time.
     */
    private boolean isStartTimeAfterEndTime(String start, String end) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        return LocalTime.parse(start, formatter).isAfter(LocalTime.parse(end, formatter));

    }
    /**
     * Validates if the provided date is today or in the future.
     */
    private boolean isDateValid(LocalDate date) {
        return !date.isBefore(LocalDate.now());
    }

    /**
     * Verifies that both start and end times are valid predefined slot times.
     */
    private boolean isTimePointValid(String start, String end) {

        return TIME_POINTS.contains(start) && TIME_POINTS.contains(end);

    }

    /**
     * Encapsulates error map creation for response.
     */
    private Map<String, Object> error(int code, String message) {
        return Map.of("statusCode", code, "message", message);
    }

    /**
     * Checks if an email belongs to a valid customer.
     */
    public boolean checkIfCustomer(String email) {
        Optional<User> userOptional = userRepository.findByOptionalEmail(email);
        return userOptional.isPresent() && "Customer".equals(userOptional.get().getRole());
    }

    /**
     * Cancels a reservation by its ID.
     */
    public Map<String, Object> cancelReservationById(String reservationId, String emailId) {
        try {
            System.out.println("Fetching waiter with emailId: " + emailId);

            Optional<Waiter> waiterOptional = waiterRepository.findWaiterById(emailId);
            if (waiterOptional.isEmpty()) {
                System.out.println("Waiter not found.");
                return error(404, "Waiter not found");
            }

            Waiter waiter = waiterOptional.get();
            List<String> reservationIds = waiter.getReservationIds();
            System.out.println("Waiter's reservations: " + reservationIds);

            System.out.println("Fetching reservation with ID: " + reservationId);

            Optional<Reservation> reservationOptional = waiterRepository.findReservationById(reservationId);
            if (reservationOptional.isEmpty()) {
                System.out.println("Reservation not found.");
                return error(400, "Reservation does not exist");
            }

            Reservation reservation = reservationOptional.get();
            System.out.println("Reservation status: " + reservation.getStatus());

            // Ensure reservation is in a cancellable state
            if (!"Reserved".equalsIgnoreCase(reservation.getStatus())) {
                System.out.println("Reservation is not in a cancellable state");
                return error(400, "Reservation not available for cancellation");
            }

            // Ensure reservation belongs to the waiter
            if (!reservationIds.contains(reservationId)) {
                System.out.println("Reservation ID " + reservationId + " not found in waiter's list");
                return error(403, "Waiter unauthorized to cancel this reservation");
            }

            // Cancel the reservation
            System.out.println("Cancelling reservation...");
            reservation.setStatus("Cancelled");
            waiterRepository.saveReservation(reservation);

            // Remove reservation ID from the waiter's reservation list
            System.out.println("Removing reservation from waiter's list...");
            reservationIds.remove(reservationId);
            waiter.setReservationIds(reservationIds);
            waiterRepository.saveWaiter(waiter);

            System.out.println("Reservation cancelled successfully");
            return Map.of(
                    "statusCode", 200,
                    "message", "Reservation cancelled successfully"
            );

        } catch (Exception e) {
            System.out.println("Exception occurred: " + e.getMessage());
            e.printStackTrace();
            return error(500, "Error cancelling reservation");
        }


    }
    private String getSlotStatusForNow(String slot, String reservationDate) {

        // Get current date and time in "Asia/Kolkata" timezone
        ZonedDateTime nowInAsia = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"));
        LocalDate today = nowInAsia.toLocalDate();          // Extract local date
        LocalTime currentTime = nowInAsia.toLocalTime();    // Extract local time

        // If the reservation is not for today, the status is "Reserved"
        if (!today.toString().equals(reservationDate)) {
            return "Reserved";
        }

        // Fetch the slot's start and end times from the TIME_SLOT_MAP
        List<String> timeRange = TIME_SLOT_MAP.get(slot);
        if (timeRange == null || timeRange.size() != 2) {
            return "Reserved"; // Fallback in case the slot is not found
        }

        LocalTime slotStart = LocalTime.parse(timeRange.get(0)); // Slot's start time
        LocalTime slotEnd = LocalTime.parse(timeRange.get(1));   // Slot's end time

        // If the current time is within the slot's time range, mark it as "In Progress"
        if (!currentTime.isBefore(slotStart) && !currentTime.isAfter(slotEnd)) {
            return "In Progress";
        }

        // Default status is "Reserved" if not currently in the slot
        return "Reserved";
    }


    public Map<String, Object> saveBooking(@Valid WaiterReservationServiceRequestDto request, User user) {
        try {
            // Validate required fields (locationId, tableNumber, date format)
            validateFields(request);

            // Extract inputs
            String startTime = request.getTimeFrom();
            String endTime = request.getTimeTo();
            String tableId = request.getTableNumber();
            String locationId = request.getLocationId();
            String userId = user.getEmail(); // Waiter's email
            String clientType = request.getClientType();
            String date = request.getDate(); // Reservation date
            String customerEmail = request.getCustomerEmailId();
            Integer noOfGuests = request.getGuestsNumber();

            logger.info("Start time: {}, End time: {}, Waiter Email: {}, Location ID: {}", startTime, endTime, userId, locationId);

            // Validate location
            Optional<Location> locationOptional = waiterRepository.findLocationById(locationId);
            if (locationOptional.isEmpty()) {
                return error(400, "Location ID not found" );
            }
            Location location = locationOptional.get();

            // Validate waiter authorization
            if (!location.getListOfWaiters().contains(userId)) {
                return error(401, "You are not authorized to reserve this table");
            }

            // Validate table ID matches the location
            if (!locationHasTable(locationId, tableId)) {
                return error(400, "Table not found for location" );
            }

            // Validate table ID format (if required)
            if (!validTableId(tableId)) {
                return error(400, "Invalid table ID format");
            }

            // Validate client type
            if (clientType == null || clientType.isEmpty()) {
                return error(400, "Client Type cannot be empty");
            }
            if ("CUSTOMER".equalsIgnoreCase(clientType) && request.getCustomerEmailId()==null||request.getCustomerEmailId().isEmpty()) {
                return error(400, "Missing Customer emailId");
            }

            // Validate customer email when client type is "Customer"
            if ("CUSTOMER".equalsIgnoreCase(clientType) && !checkIfCustomer(customerEmail)) {
                return error(404, "Customer does not exist: " + customerEmail);
            }



            // Validate number of guests
            if (noOfGuests == null || noOfGuests <= 0) {
                return error(400, "Number of guests must be greater than 0");
            }

            // Validate table capacity
            logger.info("Validating table capacity for table: {}", tableId);
            if (!tableHasCapacity(tableId, noOfGuests)) {
                return error(400, "Number of guests exceeds table capacity");
            }

            // Validate date format and ensure it is not in the past
            if (!isDateValid(LocalDate.parse(date))) {
                return error(400, "Cannot book for past dates.");
            }

            // Validate time range
            if (!isTimePointValid(startTime, endTime)) {
                return error(400, "Invalid time slot selected (start or end time mismatch)");
            }
            if (!isTimeRangeValid(LocalDate.parse(date), startTime, endTime)) {
                return error(400, "Cannot book for a past time slot.");
            }
            if (isStartTimeAfterEndTime(startTime, endTime)) {
                return error(400, "Start time cannot be after end time.");
            }

            logger.info("Reservation validation successful for location: {}", locationId);

            // Find start and end slots from time slots
            int startSlotIndex = findSlotIndex(startTime);
            int endSlotIndex = findSlotIndex(endTime);
            if (startSlotIndex == -1 || endSlotIndex == -1) {
                return error(400, "Invalid time slot range");
            }
            logger.info("Slot range: Start Slot {}, End Slot {}", startSlotIndex, endSlotIndex);

            WaiterReservationServiceResponseDto response = new WaiterReservationServiceResponseDto();

            // Process reservation creation
            for (int i = startSlotIndex; i <= endSlotIndex; i++) {
                String slot = "slot" + i;
                String reservationId = date + locationId + tableId + slot;

                // Validate if reservation already exists
                Optional<Reservation> reservedOptional = waiterRepository.findReservationById(reservationId);
                if (reservedOptional.isPresent() && (
                        "Reserved".equalsIgnoreCase(reservedOptional.get().getStatus())
                                || "In Progress".equalsIgnoreCase(reservedOptional.get().getStatus()))) {
                    return error(409, "Table already booked");
                }

                // Create new reservation
                Reservation reservation = buildReservation(reservationId, request, locationId, tableId, userId, slot);
                waiterRepository.saveReservation(reservation);

                logger.info("Reservation created successfully for slot: {}", slot);

                // Add reservation to waiter reservations list
                Optional<Waiter> waiterOptional = waiterRepository.findWaiterById(userId);
                waiterOptional.ifPresent(waiter -> {
                    waiter.getReservationIds().add(reservationId);
                    waiterRepository.saveWaiter(waiter);
                });

                // Build response for client type
                String locationAddress = location.getAddress();
                if ("visitor".equalsIgnoreCase(clientType)) {
                    response = WaiterReservationServiceResponseDto.toBookingService(reservation, locationAddress, "Visitor");
                } else {
                    Optional<User> customerOptional = userRepository.findByOptionalEmail(customerEmail);
                    if (customerOptional.isPresent()) {
                        User customer = customerOptional.get();
                        response = WaiterReservationServiceResponseDto.toBookingService(reservation, locationAddress,
                                "Customer " + customer.getFirstName() + " " + customer.getLastName());
                    }
                }
            }

            return Map.of("statusCode", 200, "body", response);

        } catch (Exception e) {
            logger.error("Error during reservation booking: {}", e.getMessage(), e);
            return error(500, "Error reserving the table");
        }
    }
    private void validateFields(WaiterReservationServiceRequestDto request) {
        if (request.getLocationId() == null || request.getLocationId().isEmpty()) {
            throw new IllegalArgumentException("Location ID cannot be empty");
        }
        if (request.getTableNumber() == null || request.getTableNumber().isEmpty()) {
            throw new IllegalArgumentException("Table Number cannot be empty.");
        }
        try {
            LocalDate.parse(request.getDate()); // Check valid date format
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Expected format: YYYY-MM-DD");
        }
    }
    private Reservation buildReservation(String reservationId, WaiterReservationServiceRequestDto request,
                                         String locationId, String tableId, String userId, String slot) {
        Reservation reservation = new Reservation();
        reservation.setId(reservationId);
        reservation.setStatus(getSlotStatusForNow(slot, request.getDate()));
        reservation.setLocationAddress(locationId);
        reservation.setTableId(tableId);
        reservation.setDate(request.getDate());
        reservation.setTimeSlot(slot);
        reservation.setPreOrder(new ArrayList<>());
        reservation.setNoOfGuests(request.getGuestsNumber());
        reservation.setFeedbackId("");
        reservation.setBookedAt(LocalTime.now());
        reservation.setBookedBy("Waiter");

        if ("visitor".equalsIgnoreCase(request.getClientType())) {
            reservation.setUserId("Visitor");
            reservation.setBookedFor("Visitor");
        } else {
            reservation.setUserId(request.getCustomerEmailId());
            reservation.setBookedFor("Customer");
        }
        reservation.setWaiterId(userId);

        return reservation;
    }
    private int findSlotIndex(String time) {
        for (Map.Entry<String, List<String>> entry : TIME_SLOT_MAP.entrySet()) {
            if (entry.getValue().contains(time)) {
                return Integer.parseInt(entry.getKey().substring(4)); // Extract slot index
            }
        }
        return -1; // Invalid slot
    }
    public boolean cancelReservation(String reservationId, String waiterId) {
        logger.info("Attempting to cancel reservation '{}' by waiter '{}'", reservationId, waiterId);

        // Fetch reservation (if it exists)
        Optional<Reservation> reservationOptional = waiterRepository.findReservationById(reservationId);

        if (reservationOptional.isEmpty()) {
            logger.warn("Reservation '{}' not found", reservationId);
            throw new IllegalArgumentException("Reservation not found for ID: " + reservationId);
        }

        Reservation reservation = reservationOptional.get();

        // Check if the reservation belongs to the authenticated waiter
        if (!reservation.getWaiterId().equals(waiterId)) {
            logger.warn("Waiter '{}' is not authorized to cancel reservation '{}'", waiterId, reservationId);
            throw new IllegalArgumentException("You are not authorized to cancel this reservation.");
        }

        // Perform cancellation
        reservation.setStatus("Cancelled");
        updateWaiterAssignmentsAfterCancelling(reservation);
        try {
            waiterRepository.saveReservation(reservation);
            logger.info("Reservation '{}' successfully cancelled by waiter '{}'", reservationId, waiterId);
            return true;
        } catch (Exception e) {
            logger.error("Error occurred while saving cancellation for reservation '{}': {}", reservationId, e.getMessage(), e);
            throw new IllegalStateException("An error occurred while saving the reservation cancellation");
        }
    }


    public   void updateWaiterAssignmentsAfterCancelling(Reservation reservation) {

        String waiterId = reservation.getWaiterId();

        // Fetch the waiter

        Waiter waiter = waiterRepository.findById(waiterId)

                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Waiter not found for ID: " + waiterId));

        // Remove reservation from the waiter’s assigned reservations

        List<String> reservations = new ArrayList<>(waiter.getReservationIds());

        if (reservations.remove(reservation.getId())) {

            waiter.setReservationIds(reservations);

            waiterRepository.save(waiter);

        }

    }

}

