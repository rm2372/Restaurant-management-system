package com.epam.edai.run8.team14.repository;

import com.epam.edai.run8.team14.model.Location;
import com.epam.edai.run8.team14.model.ResTable;
import com.epam.edai.run8.team14.model.Reservation;
import com.epam.edai.run8.team14.model.Waiter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class WaiterRepository {
    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;

    private DynamoDbTable<Waiter> getTable() {
        return dynamoDbEnhancedClient.table("Waiter14", TableSchema.fromBean(Waiter.class));
    }

    private DynamoDbTable<Location> getLocationTable() {
        return dynamoDbEnhancedClient.table("Location14", TableSchema.fromBean(Location.class));
    }

    private DynamoDbTable<Reservation> getReservationTable() {
        return dynamoDbEnhancedClient.table("Reservation14", TableSchema.fromBean(Reservation.class));
    }

    private DynamoDbTable<ResTable> getResTable() {
        return dynamoDbEnhancedClient.table("ResTable14", TableSchema.fromBean(ResTable.class));
    }

    public Optional<Waiter> findById(String waiterId) {
        Key key = Key.builder().partitionValue(waiterId).build();
        Waiter waiter = getTable().getItem(key);
        return Optional.ofNullable(waiter);
    }

    public List<Waiter> findByLocationId(String locationId) {
        // Note: This implementation assumes a global secondary index exists on locationId
        // In a real implementation, you'd need to query the appropriate index
        List<Waiter> waiters = new ArrayList<>();
        getTable().scan().items().forEach(waiter -> {
            if (locationId.equals(waiter.getLocationId())) {
                waiters.add(waiter);
            }
        });
        return waiters;
    }

    public Waiter save(Waiter waiter) {
        getTable().putItem(waiter);
        return waiter;
    }

    public void saveWaiter(Waiter waiter) {

        getTable().putItem(waiter);

    }

    public void saveReservation(Reservation reservation) {

        getReservationTable().putItem(reservation);

    }

    public Optional<Waiter> findWaiterById(String waiterId) {

        if(waiterId==null||waiterId.isEmpty()){

            throw  new IllegalArgumentException("waiter id cannot be null");

        }

        Waiter result = getTable().getItem(r -> r.key(Key.builder().partitionValue(waiterId).build()));

        return Optional.ofNullable(result);

    }

    public void deleteWaiterById(String waiterId) {

        getTable().deleteItem(r -> r.key(Key.builder().partitionValue(waiterId).build()));

    }

    public List<Waiter> findAllWaiters() {

        return getTable().scan().items().stream().collect(Collectors.toList());

    }

    // ----- Location Table Methods (Add only if needed) -----

    public Optional<Location> findLocationById(String locationId) {

        Location result = getLocationTable().getItem(r -> r.key(Key.builder().partitionValue(locationId).build()));

        return Optional.ofNullable(result);

    }

    // ----- Reservation Table Methods (Add only if needed) -----

    public Optional<Reservation> findReservationById(String reservationId) {

        Reservation result = getReservationTable().getItem(r -> r.key(Key.builder().partitionValue(reservationId).build()));

        return Optional.ofNullable(result);

    }

    // ----- ResTable Table Methods (Add only if needed) -----

    public Optional<ResTable> findResTableById(String resTableId) {

        ResTable result = getResTable().getItem(r -> r.key(Key.builder().partitionValue(resTableId).build()));

        return Optional.ofNullable(result);

    }

}
