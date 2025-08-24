package com.epam.edai.run8.team14.service;


import com.epam.edai.run8.team14.dto.Dish.DishByIdDTO;
import com.epam.edai.run8.team14.dto.Dish.DishDTO;
import com.epam.edai.run8.team14.dto.Dish.DishesPopularDTO;
import com.epam.edai.run8.team14.model.Dish;

import com.epam.edai.run8.team14.repository.DishRepository;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;


import java.util.Comparator;

import java.util.Map;

import java.util.stream.Collectors;

import java.util.List;

@Service

public class DishService {

    @Autowired

    DishRepository dishRepo;

    public DishService(DishRepository dishRepo) {

        this.dishRepo=dishRepo;

    }

    public Map<String,Object> getDishById(String id) {

        try {

            // Fetch the Dish entity from the repository

            Dish dish = dishRepo.getDish(id);

            // Check if the dish exists in the database

            if (dish == null) {

                return Map.of(

                        "statusCode", 404,

                        "body", Map.of("message", "Dish not found with ID: " + id)

                );

            }

            // Map the Dish entity to DishByIdDto for response

            // Success case: Return the DTO along with 200 OK status

            return Map.of(

                    "statusCode", 200,

                    "body",  DishByIdDTO.toMap(dish)

            );

        } catch (Exception e) {

            // Log the exception (optional, useful for debugging)

            // You can use a logger here instead of system print

            e.printStackTrace();

            // Handle unexpected errors with a 500 Internal Server Error response

            return Map.of(

                    "statusCode", 500,

                    "body", Map.of("message", "Error retrieving dish: " + e.getMessage())

            );

        }

    }


    public Map<String, Object> getSelectedDish(String type, String sortCriteriaa) {

        try{

            String[] params = sortCriteriaa.split(",");

            List<Dish> listSelectedType = dishRepo.getDishByType(type);

            if(listSelectedType==null || listSelectedType.isEmpty()){

                return Map.of("statusCode",204,

                        "message","no dish of type "+type+ " is found"

                );

            }

            String basis = params[0];

            String order = params[1];

            Comparator<Dish> comparator;

            switch (basis) {

                case "popularity":

                    comparator = Comparator.comparingDouble(Dish::getOrder);

                    break;

                case "price":

                    comparator = Comparator.comparingDouble(dish -> Double.parseDouble(dish.getPrice()));

                    break;

                default:

                    comparator = Comparator.comparingDouble(Dish::getOrder);

                    break;

            }

            if (order.equals("desc")) {

                comparator = comparator.reversed();

            } else if (!order.equals("asc")) {

                return Map.of("statusCode",400,

                        "message","sorting criteria not allowed"

                );

            }

            List<DishDTO> dishes = listSelectedType.stream()

                    .sorted(comparator)

                    .map(DishDTO::new)

                    .collect(Collectors.toList());

            return Map.of("statusCode",200,

                    "body",dishes

            );

        }

        catch(Exception e){

            return Map.of(

                    "statusCode",500,

                    "message","error retrieving the data"

            );

        }

    }

    public List<DishesPopularDTO> getPopularDishes() {

        return dishRepo.getAllDishesSortedByPopularity().stream().map(DishesPopularDTO::new).toList();

    }

}

