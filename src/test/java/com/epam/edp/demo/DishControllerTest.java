package com.epam.edp.demo;

import com.epam.edai.run8.team14.controller.DishController;

import com.epam.edai.run8.team14.service.DishService;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;

import org.mockito.InjectMocks;

import org.mockito.Mock;

import org.mockito.MockitoAnnotations;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.*;

public class DishControllerTest {

    @InjectMocks

    private DishController dishController;

    @Mock

    private DishService dishService;

    @BeforeEach

    public void setUp() {

        MockitoAnnotations.openMocks(this);

    }


    @Test

    public void testGetDishById_success() {

        // Arrange

        String dishId = "123";

        Map<String, Object> mockDish = Map.of("name", "Pasta", "price", 10);

        Map<String, Object> serviceResponse = Map.of(

                "statusCode", 200,

                "body", mockDish

        );

        when(dishService.getDishById(dishId)).thenReturn(serviceResponse);

        // Act

        ResponseEntity<?> response = dishController.getDishById(dishId);

        // Assert

        assertNotNull(response);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertEquals(mockDish, response.getBody());

        verify(dishService, times(1)).getDishById(dishId);

    }


}


