package com.epam.edai.run8.team14.dto.Waiter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WaiterReservationServiceRequestDto {

    @NotBlank(message = "Location ID cannot be empty")
    private String locationId;

    @NotBlank(message = "Table number cannot be empty")
    private String tableNumber;

    @NotBlank(message = "Date cannot be empty")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Invalid date format. Expected format: YYYY-MM-DD")
    private String date;

    @NotBlank(message = "Start time cannot be empty")
    @Pattern(regexp = "^([01]?\\d|2[0-3]):[0-5]\\d$", message = "Invalid start time format. Use HH:mm.")
    private String timeFrom;

    @NotBlank(message = "End time cannot be empty")
    @Pattern(regexp = "^([01]?\\d|2[0-3]):[0-5]\\d$", message = "Invalid end time format. Use HH:mm.")
    private String timeTo;

    @Positive(message = "Number of guests must be greater than 0")
    private Integer guestsNumber;

    @NotBlank(message = "Client type cannot be empty")
    private String clientType;

    private String customerEmailId; // Can be nullable if clientType is "Visitor"

    // Getters and setters
    // ...
}