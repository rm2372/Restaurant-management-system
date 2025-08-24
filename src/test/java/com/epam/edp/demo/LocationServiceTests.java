package com.epam.edp.demo;


import com.epam.edai.run8.team14.dto.Dish.DishesPopularDTO;

import com.epam.edai.run8.team14.dto.Location.LocationDTO;

import com.epam.edai.run8.team14.dto.Location.PageFeedbackDTO;

import com.epam.edai.run8.team14.dto.Location.SpecialDishDTO;


import com.epam.edai.run8.team14.model.Dish;

import com.epam.edai.run8.team14.model.Feedback;

import com.epam.edai.run8.team14.model.Location;

import com.epam.edai.run8.team14.repository.DishRepository;

import com.epam.edai.run8.team14.repository.FeedbackRepository;

import com.epam.edai.run8.team14.repository.LocationRepository;

import com.epam.edai.run8.team14.service.LocationService;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;

import org.mockito.InjectMocks;

import org.mockito.Mock;

import org.mockito.MockitoAnnotations;

import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;

import java.util.List;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.*;

public class LocationServiceTests {

    @InjectMocks

    private LocationService locationService;

    @Mock

    private LocationRepository locationRepository;

    @Mock

    private DishRepository dishRepository;

    @Mock

    private FeedbackRepository feedbackRepository;

    @BeforeEach

    public void setUp() {

        MockitoAnnotations.openMocks(this); // Initialize Mocks

    }

    // -----------------------------

    // TESTS FOR getTablesByLocationId

    // -----------------------------

    @Test

    public void testGetTablesByLocationId_Valid() {

        // Arrange

        String locationId = "loc123";

        Location location = new Location();

        location.setId(locationId);

        location.setTables(List.of("table1", "table2", "table3"));

        when(locationRepository.findById(locationId)).thenReturn(location);

        // Act

        List<String> tables = locationService.getTablesByLocationId(locationId);

        // Assert

        assertNotNull(tables);

        assertEquals(3, tables.size());

        assertEquals(List.of("table1", "table2", "table3"), tables);

        verify(locationRepository, times(1)).findById(locationId);

    }

    // -----------------------------

    // TESTS FOR getAllDishesSortedByPopularity

    // -----------------------------


    @Test

    public void testGetSpecialityDishes_Valid() {

        // Arrange

        String locationId = "loc123";

        Location location = new Location();

        location.setId(locationId);

        location.setSpecialDishes(List.of("dish1", "dish2"));

        Dish dish1 = new Dish();

        dish1.setName("Dish1");

        dish1.setImageUrl("ImageURL1");

        dish1.setPrice("10.99");

        dish1.setWeight("300g");

        dish1.setOrder(5);

        Dish dish2 = new Dish();

        dish2.setName("Dish2");

        dish2.setImageUrl("ImageURL2");

        dish2.setPrice("20.99");

        dish2.setWeight("500g");

        dish2.setOrder(7);

        when(locationRepository.findById(locationId)).thenReturn(location);

        when(dishRepository.getDish("dish1")).thenReturn(dish1);

        when(dishRepository.getDish("dish2")).thenReturn(dish2);

        // Act

        List<SpecialDishDTO> dishes = locationService.getSpecialityDishes(locationId);

        // Assert

        assertNotNull(dishes);

        assertEquals(2, dishes.size());

        assertEquals("Dish1", dishes.get(0).getName());

        assertEquals("Dish2", dishes.get(1).getName());

        verify(locationRepository, times(1)).findById(locationId);

        verify(dishRepository, times(1)).getDish("dish1");

        verify(dishRepository, times(1)).getDish("dish2");

    }

    @Test

    public void testGetSpecialityDishes_LocationNotFound() {

        // Arrange

        String locationId = "loc123";

        when(locationRepository.findById(locationId)).thenReturn(null);

        // Act & Assert

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {

            locationService.getSpecialityDishes(locationId);

        });

        assertEquals("404 NOT_FOUND \"Location not found with id: loc123\"", exception.getMessage());

        verify(locationRepository, times(1)).findById(locationId);

        verifyNoInteractions(dishRepository);

    }

}
