package com.epam.edai.run8.team14.dto.Dish;

// for /dishes

import com.epam.edai.run8.team14.model.Dish;

import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;

@Data

public class DishDTO {

    private String id;

    private String name;

    private String previewImageUrl;

    private String price;

    private String state;

    private String weight;

    public DishDTO(Dish dish) {

        this.id = dish.getId();

        this.name = dish.getName();

        this.previewImageUrl = dish.getImageUrl();

        this.price = dish.getPrice();

        this.state = dish.getState();

        this.weight = dish.getWeight();

    }

}


