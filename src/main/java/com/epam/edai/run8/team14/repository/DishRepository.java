package com.epam.edai.run8.team14.repository;

import com.epam.edai.run8.team14.model.Dish;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Repository;

import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;

import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;

import software.amazon.awssdk.enhanced.dynamodb.Key;

import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import software.amazon.awssdk.enhanced.dynamodb.model.ScanEnhancedRequest;

import software.amazon.awssdk.services.dynamodb.model.DynamoDbException;

import java.util.List;

import java.util.stream.Collectors;

@Repository


public class DishRepository {

    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;

    @Autowired

    public DishRepository(DynamoDbEnhancedClient dynamoDbEnhancedClient) {

        this.dynamoDbEnhancedClient = dynamoDbEnhancedClient;

    }

    public DynamoDbTable<Dish> getTable() {

        return dynamoDbEnhancedClient.table("Dish14", TableSchema.fromBean(Dish.class));

    }

    public Dish getDish(String id) {

        Key key = Key.builder().partitionValue(id).build();

        return getTable().getItem(key);

    }


    public List<Dish> getDishByType(String type) {

        try {

            return getTable().scan(ScanEnhancedRequest.builder().build()).items()

                    .stream()

                    .filter(dish -> dish.getDishType().equalsIgnoreCase(type))

                    .collect(Collectors.toList());

        } catch (DynamoDbException e) {

            throw new RuntimeException("Failed to retrieve dishes", e);

        }

    }

    public List<Dish> getAllDishesSortedByPopularity() {

        try {

            return getTable().scan(ScanEnhancedRequest.builder().build()).items()

                    .stream().

                    sorted((d1, d2) -> Integer.compare(d2.getOrder(), d1.getOrder()))

                    .limit(4) // ui have four popular dishes only

                    .collect(Collectors.toList());

        } catch (DynamoDbException e) {

            throw new RuntimeException("Failed to retrieve dishes", e);

        }

    }

}
