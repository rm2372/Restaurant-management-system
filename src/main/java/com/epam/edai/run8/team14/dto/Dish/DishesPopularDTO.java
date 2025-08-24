package com.epam.edai.run8.team14.dto.Dish;

import com.epam.edai.run8.team14.model.Dish;

import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;

@Data

public class DishesPopularDTO {

    private String name;

    private String previewImageUrl;

    private String price;

    private String weight;

    public DishesPopularDTO(Dish dish) {

        this.name = dish.getName();

        this.previewImageUrl = dish.getImageUrl();

        this.price = dish.getPrice();

        this.weight = dish.getWeight();

    }

}
