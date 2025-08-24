package com.epam.edai.run8.team14.repository;


import com.epam.edai.run8.team14.model.Location;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class LocationRepository {

    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;

    private DynamoDbTable<Location> getTable() {
        // Map to the DynamoDB table called "Location14"
        return dynamoDbEnhancedClient.table("Location14", TableSchema.fromBean(Location.class));
    }

    public void save(Location location) {
        getTable().putItem(location);
    }

    public Location findById(String id) {
        return getTable().scan().items().stream()
                .filter(location -> id.equals(location.getId()))  // Assuming `getId` is the unique ID field in Location
                .findFirst()
                .orElse(null);
    }

    public boolean existsById( String id) {
        return findById(id) != null;
    }

    public List<Location> findAll() {
        return getTable().scan().items().stream().toList();
    }

    public void deleteById(String id) {
        Location location = findById(id);
        if (location != null) {
            getTable().deleteItem(location);
        }
    }

}
