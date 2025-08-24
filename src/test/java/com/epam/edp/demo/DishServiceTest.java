package com.epam.edp.demo;
import com.epam.edai.run8.team14.model.Dish;
import com.epam.edai.run8.team14.repository.DishRepository;
import com.epam.edai.run8.team14.service.DishService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class DishServiceTest {

    @Mock

    private DishRepository dishRepo;

    @InjectMocks

    private DishService dishService;

    @BeforeEach

    void setUp() {

        MockitoAnnotations.openMocks(this);

    }


    @Test

    void testGetDishById_Found() {

        Dish dish = createSampleDish("d1", "Pizza");

        when(dishRepo.getDish("d1")).thenReturn(dish);

        Map<String, Object> result = dishService.getDishById("d1");

        assertEquals(200, result.get("statusCode"));

        assertEquals("Pizza", ((Map<?, ?>) result.get("body")).get("name"));

    }

    @Test

    void testGetDishById_NotFound() {

        when(dishRepo.getDish("d2")).thenReturn(null);

        Map<String, Object> result = dishService.getDishById("d2");

        assertEquals(404, result.get("statusCode"));

        assertTrue(((Map<?, ?>) result.get("body")).get("message").toString().contains("Dish not found"));

    }

    @Test

    void testGetDishById_Exception() {

        when(dishRepo.getDish("ex")).thenThrow(new RuntimeException("DB error"));

        Map<String, Object> result = dishService.getDishById("ex");

        assertEquals(500, result.get("statusCode"));

        assertTrue(((Map<?, ?>) result.get("body")).get("message").toString().contains("Error retrieving dish"));

    }

    // === TEST 2: getSelectedDish ===

    @Test

    void testGetSelectedDish_SortedAscByPrice() {

        List<Dish> dishes = List.of(

                createDish("1", "Burger", "10.00", 3),

                createDish("2", "Fries", "5.00", 2)

        );

        when(dishRepo.getDishByType("fastfood")).thenReturn(dishes);

        Map<String, Object> result = dishService.getSelectedDish("fastfood", "price,asc");

        assertEquals(200, result.get("statusCode"));

        List<?> resultList = (List<?>) result.get("body");

        assertEquals("Fries", ((Map<?, ?>) toMap(resultList.get(0))).get("name")); // cheapest first

    }

    @Test

    void testGetSelectedDish_SortedDescByPopularity() {

        List<Dish> dishes = List.of(

                createDish("1", "Pizza", "15", 5),

                createDish("2", "Burger", "12", 10)

        );

        when(dishRepo.getDishByType("snacks")).thenReturn(dishes);

        Map<String, Object> result = dishService.getSelectedDish("snacks", "popularity,desc");

        assertEquals(200, result.get("statusCode"));

        List<?> resultList = (List<?>) result.get("body");

        assertEquals("Burger", ((Map<?, ?>) toMap(resultList.get(0))).get("name")); // most popular first

    }

    @Test

    void testGetSelectedDish_InvalidOrder() {

        when(dishRepo.getDishByType("snacks")).thenReturn(List.of(createDish("1", "Test", "5", 1)));

        Map<String, Object> result = dishService.getSelectedDish("snacks", "price,random");

        assertEquals(400, result.get("statusCode"));

        assertTrue(result.get("message").toString().contains("sorting criteria not allowed"));

    }

    @Test

    void testGetSelectedDish_NoDishFound() {

        when(dishRepo.getDishByType("unknown")).thenReturn(Collections.emptyList());

        Map<String, Object> result = dishService.getSelectedDish("unknown", "price,asc");

        assertEquals(204, result.get("statusCode"));

        assertTrue(result.get("message").toString().contains("no dish of type"));

    }

    @Test

    void testGetSelectedDish_Exception() {

        when(dishRepo.getDishByType("error")).thenThrow(new RuntimeException("DB failed"));

        Map<String, Object> result = dishService.getSelectedDish("error", "price,asc");

        assertEquals(500, result.get("statusCode"));

        assertTrue(result.get("message").toString().contains("error retrieving the data"));

    }

    // === TEST 3: getPopularDishes ===

    @Test

    void testGetPopularDishes_Success() {

        List<Dish> dishes = List.of(

                createDish("1", "Pizza", "20", 10),

                createDish("2", "Burger", "12", 8)

        );

        when(dishRepo.getAllDishesSortedByPopularity()).thenReturn(dishes);

        var result = dishService.getPopularDishes();

        assertEquals(2, result.size());

        assertEquals("Pizza", result.get(0).getName());

    }

    // === Utility Methods ===

    private Dish createSampleDish(String id, String name) {

        Dish dish = new Dish();

        dish.setId(id);

        dish.setName(name);

        dish.setCalories("300");

        dish.setCarbohydrates("30");

        dish.setDescription("desc");

        dish.setDishType("veg");

        dish.setFats("10");

        dish.setImageUrl("img");

        dish.setPrice("12");

        dish.setProteins("15");

        dish.setState("active");

        dish.setVitamins("A");

        dish.setWeight("250g");

        dish.setOrder(5);

        return dish;

    }

    private Dish createDish(String id, String name, String price, int popularity) {

        Dish dish = new Dish();

        dish.setId(id);

        dish.setName(name);

        dish.setPrice(price);

        dish.setOrder(popularity);

        dish.setImageUrl("img");

        dish.setState("active");

        dish.setWeight("200g");

        return dish;

    }

    private Map<String, Object> toMap(Object obj) {

        // simulate DishDTO or DishesPopularDTO's constructor for easy name comparison

        if (obj instanceof com.epam.edai.run8.team14.dto.Dish.DishDTO dto) {

            return Map.of("name", dto.getName());

        } else if (obj instanceof com.epam.edai.run8.team14.dto.Dish.DishesPopularDTO dto) {

            return Map.of("name", dto.getName());

        }

        return Map.of();

    }

}

