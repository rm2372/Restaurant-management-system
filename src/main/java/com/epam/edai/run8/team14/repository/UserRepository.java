package com.epam.edai.run8.team14.repository;

import com.epam.edai.run8.team14.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.sts.endpoints.internal.Value;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepository {
    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;

    private DynamoDbTable<User> getTable() {
        return dynamoDbEnhancedClient.table("Users", TableSchema.fromBean(User.class));
    }

    public void save(User user) {
        getTable().putItem(user);
    }

    public User findByEmail(String email) {
        return getTable().scan().items().stream()
                .filter(item -> email.equals(item.getEmail()))
                .findFirst()
                .orElse(null);
    }
    public Optional<User> findByOptionalEmail(String email) {
        return getTable().scan().items().stream()
                .filter(item -> email.equals(item.getEmail()))
                .findFirst();
    }

    public boolean existsByEmail(String email) {
        return findByEmail(email) != null;
    }

    public String roleByEmail(String email) {
        User user = findByEmail(email);
        return user.getRole();
    }

    public String getFullNameByEmail(String email){
        User user=findByEmail(email);
        return user.getFirstName()+" "+user.getLastName();
    }
}