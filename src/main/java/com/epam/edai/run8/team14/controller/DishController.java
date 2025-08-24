package com.epam.edai.run8.team14.controller;

import com.epam.edai.run8.team14.dto.Dish.DishesPopularDTO;
import com.epam.edai.run8.team14.service.DishService;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

import java.util.Map;

@RestController
@CrossOrigin(
        origins = "*",
        allowedHeaders = {
                "Content-Type",
                "X-Amz-Date",
                "Authorization",
                "X-Api-Key",
                "X-Amz-Security-Token"
        },
        methods = {
                RequestMethod.GET,
                RequestMethod.PUT,
                RequestMethod.POST,
                RequestMethod.DELETE,
                RequestMethod.OPTIONS
        }
)
@RequestMapping("/dishes")

public class DishController {

    @Autowired

    DishService dishService;

    public DishController(DishService dishService) {

        this.dishService = dishService;

    }

    @GetMapping

    public ResponseEntity<Object> getAllDishes(

            @RequestParam(value = "dishType", required = false) String dishType,

            @RequestParam(value = "sort", required = false) String sortCriteria) {

        try {

            String type = (dishType != null && !dishType.isEmpty()) ? dishType : "Appetizers";

            String sortCriteriaa = (sortCriteria != null && !sortCriteria.isEmpty()) ? sortCriteria : "popularity,desc";

            Map<String, Object> response = dishService.getSelectedDish(type, sortCriteriaa);

            int statusCode = (Integer) response.get("statusCode");

            if (statusCode == 200) {

                return ResponseEntity

                        .status(HttpStatus.OK)

                        .body(Map.of("content", response.get("body")));

            }

            return ResponseEntity

                    .status(statusCode)

                    .body(Map.of("content", response.get("body")));

        } catch (Exception e) {

            return ResponseEntity

                    .status(500)

                    .body("Internal server error: " + e.getMessage());

        }

    }



    @GetMapping("/{id}")

    public ResponseEntity<Object> getDishById(@PathVariable("id") String dishId) {

        try {

            if (dishId == null || dishId.isEmpty()) {

                return ResponseEntity

                        .status(HttpStatus.BAD_REQUEST)

                        .body(Map.of("message", "Missing dish ID in path parameters"));

            }

            // Call the service to retrieve dish data

            Map<String, Object> serviceResponse = dishService.getDishById(dishId);

            int statusCode = (Integer) serviceResponse.get("statusCode");

            // Cast body to a map for further processing

            Map<String, Object> responseBody = (Map<String, Object>) serviceResponse.get("body");

            // Return success or error response based on service status code

            return (statusCode == 200)

                    ? ResponseEntity.ok(responseBody)

                    : ResponseEntity

                    .status(HttpStatus.valueOf(statusCode))

                    .body(Map.of("message", responseBody.get("message")));

        } catch (Exception e) {

            // Handle unexpected errors gracefully and return a 500 response

            return ResponseEntity

                    .status(HttpStatus.INTERNAL_SERVER_ERROR)

                    .body(Map.of("message", "Internal Server Error: " + e.getMessage()));

        }

    }

    @GetMapping("/popular")

    public ResponseEntity<Object> getAllPopularDishes() {

        try {

            List<DishesPopularDTO> popularDishes = dishService.getPopularDishes();

            return ResponseEntity

                    .status(200)

                    .body(popularDishes);

        } catch (Exception e) {

            return ResponseEntity

                    .status(500)

                    .body("Internal Server Error: " + e.getMessage());

        }

    }

}

