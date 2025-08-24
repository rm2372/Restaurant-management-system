package com.epam.edai.run8.team14.dto.Location;

import com.epam.edai.run8.team14.model.Dish;

import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;

@Data

@AllArgsConstructor

@NoArgsConstructor

public class SpecialDishDTO {

    private String name;

    private String price;

    private String weight;

    private String imageUrl;

    public SpecialDishDTO(Dish dish) {

        this.name = dish.getName();

        this.price = dish.getPrice();

        this.weight = dish.getPrice();

        this.imageUrl = dish.getImageUrl();

    }

}

