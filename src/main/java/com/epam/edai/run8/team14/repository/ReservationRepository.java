package com.epam.edai.run8.team14.repository;

import com.epam.edai.run8.team14.model.Reservation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.ScanEnhancedRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;



@Repository
@RequiredArgsConstructor
public class ReservationRepository {
    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;

    // Helper method to get the DynamoDB table for reservations
    private DynamoDbTable<Reservation> getTable() {
        return dynamoDbEnhancedClient.table("Reservation14", TableSchema.fromBean(Reservation.class));
    }

    /**
     * Fetches reservations for a specific customer by their user ID (email).
     *
     * @param userId The User ID to filter reservations.
     * @return List of reservations for the specific user.
     */
    public List<Reservation> findByUserId(String userId) {
        // Scans all items and filters by userId
        return getTable().scan().items().stream()
                .filter(reservation -> userId.equalsIgnoreCase(reservation.getUserId()))
                .collect(Collectors.toList());
    }

    // New method: Fetch a reservation by its ID (Partition Key)
    public Reservation findById(String reservationId) {
        return getDefaultTable().getItem(Key.builder().partitionValue(reservationId).build());
    }

    public Reservation findById(String tableName, String reservationId) {
        return getTable().getItem(Key.builder().partitionValue(reservationId).build());
    }

    private DynamoDbTable<Reservation> getDefaultTable() {
        return dynamoDbEnhancedClient.table("Reservation14", TableSchema.fromBean(Reservation.class));
    }

    // Existing method: Save or update a reservation
    public void save(Reservation reservation) {
        getTable().putItem(reservation);
    }

    public List<Reservation> findAll() {
        List<Reservation> reservations = new ArrayList<>();

        try {
            dynamoDbEnhancedClient.table("Reservation14", TableSchema.fromBean(Reservation.class))
                    .scan(ScanEnhancedRequest.builder().build())
                    .items()
                    .forEach(reservations::add);

            return reservations;

        } catch (Exception e) {
            throw new RuntimeException("Error fetching reservations from the table.", e);
        }
    }

    public void delete(Reservation reservation) {

        Key key = Key.builder().partitionValue(reservation.getId()).build();

        getTable().deleteItem(key);

    }


}