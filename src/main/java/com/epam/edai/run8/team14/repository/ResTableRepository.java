package com.epam.edai.run8.team14.repository;

import com.epam.edai.run8.team14.model.ResTable;

import lombok.AllArgsConstructor;

import org.springframework.stereotype.Repository;

import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;

import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;

import software.amazon.awssdk.enhanced.dynamodb.Key;

import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.ArrayList;

import java.util.List;

import java.util.Optional;

@Repository

public class ResTableRepository {

    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;

    private final DynamoDbTable<ResTable> tableTable;


    public ResTableRepository(DynamoDbEnhancedClient dynamoDbEnhancedClient) {

        this.dynamoDbEnhancedClient=dynamoDbEnhancedClient;

        this.tableTable = dynamoDbEnhancedClient.table("ResTable14", TableSchema.fromBean(ResTable.class));

    }

    public Optional<ResTable> findById(String tableId) {

        Key key = Key.builder().partitionValue(tableId).build();

        ResTable table = tableTable.getItem(key);

        return Optional.ofNullable(table);

    }


    public ResTable save(ResTable table) {

        tableTable.putItem(table);

        return table;

    }

}
