package com.epam.edai.run8.team14.dto.Dish;

import com.epam.edai.run8.team14.model.Dish;

import lombok.Data;

import java.util.Map;

@Data

public class DishByIdDTO {

    private String calories;

    private String carbohydrates;

    private String description;

    private String dishType;

    private String fats;

    private String id;

    private String imageUrl;

    private String name;

    private String price;

    private String proteins;

    private String state;

    private String vitamins;

    private String weight;

    public static Map<String, Object> toMap(Dish dish) {

        return Map.ofEntries(

                Map.entry("calories", dish.getCalories()),

                Map.entry("carbohydrates", dish.getCarbohydrates()),

                Map.entry("description", dish.getDescription()),

                Map.entry("dishType", dish.getDishType()),

                Map.entry("fats", dish.getFats()),

                Map.entry("id", dish.getId()),

                Map.entry("imageUrl", dish.getImageUrl()),

                Map.entry("name", dish.getName()),

                Map.entry("price", dish.getPrice()),

                Map.entry("proteins", dish.getProteins()),

                Map.entry("state", dish.getState()),

                Map.entry("vitamins", dish.getVitamins()),

                Map.entry("weight", dish.getWeight())

        );

    }

}

