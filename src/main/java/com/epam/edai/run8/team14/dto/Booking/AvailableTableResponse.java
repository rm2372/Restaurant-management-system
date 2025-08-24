package com.epam.edai.run8.team14.dto.Booking;


import lombok.AllArgsConstructor;

import lombok.Data;

import java.util.List;

import java.util.Map;

@Data

@AllArgsConstructor

public class AvailableTableResponse {

    private String locationId;

    private String locationAddress;

    private String tableNumber;

    private List<String> availableSlots;

    private String capacity;

    public static AvailableTableResponse toAvailableTableResponse(

            Map.Entry<String, Map<String, Boolean>> entry, String locationId, String locationAddress, Integer capacity) {

        String tableId = entry.getKey();

        List<String> availableSlots = entry.getValue().entrySet()

                .stream()

                .filter(Map.Entry::getValue) // Filter for true/available slots

                .sorted(Map.Entry.comparingByKey()) // Ensure ascending order

                .map(Map.Entry::getKey)

                .toList();

        return new AvailableTableResponse(locationId, locationAddress, tableId, availableSlots, String.valueOf(capacity));

    }

}

