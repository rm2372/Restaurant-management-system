package com.epam.edai.run8.team14.repository;


import com.epam.edai.run8.team14.model.Feedback;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Repository;

import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.List;
import java.util.stream.Collectors;

@Repository

@RequiredArgsConstructor

public class FeedbackRepository {

    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;

    private DynamoDbTable<Feedback> getTable() {

        return dynamoDbEnhancedClient.table("Feedback14",TableSchema.fromBean(Feedback.class));

    }

    /**

     * Retrieve feedback by its ID.

     *

     * @param feedbackId Feedback ID

     * @return Feedback object or null if not found

     */

    public Feedback findById(String feedbackId) {

        return getTable().getItem(Key.builder().partitionValue(feedbackId).build());

    }

    public void save(Feedback feedback) {

        getTable().putItem(feedback); // Save or update feedback in DynamoDB

    }


    public List<Feedback> findByLocationId(String locationId) {
        return getTable().scan(r -> r
                        .filterExpression(Expression.builder()
                                .expression("locationId = :loc")
                                .putExpressionValue(":loc", AttributeValue.builder().s(locationId).build())
                                .build()
                        ))
                .items()
                .stream()
                .collect(Collectors.toList());
    }


}
