package com.epam.edai.run8.team14.dto.Location;
import com.epam.edai.run8.team14.model.Location;

import lombok.Data;

@Data

public class LocationDTO {

    private String id;

    private String address;

    private int totalCapacity;

    private String imageUrl;

    private double rating;

    private String description;

    private double averageOccupancy;

    public LocationDTO(Location location){

        this.id = location.getId();

        this.address = location.getAddress();

        this.totalCapacity = location.getTotalCapacity();

        this.imageUrl = location.getImageUrl();

        this.rating = location.getRating();

        this.description = location.getDescription();

        this.averageOccupancy = location.getAverageOccupancy();

    }

}


