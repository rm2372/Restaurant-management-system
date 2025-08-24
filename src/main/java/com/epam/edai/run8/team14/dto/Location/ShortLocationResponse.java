package com.epam.edai.run8.team14.dto.Location;

import com.epam.edai.run8.team14.model.Location;

import lombok.AllArgsConstructor;

import lombok.Data;

@Data

@AllArgsConstructor

public class ShortLocationResponse {

    private String id;

    private String address;

    /**

     * Map a `Location` object to a simplified `ShortLocationResponse`.

     */

    public static ShortLocationResponse toShortLocationResponse(Location location) {

        return new ShortLocationResponse(location.getId(), location.getAddress());

    }

}
