package com.epam.edai.run8.team14.model;


import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondarySortKey;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@DynamoDbBean
public class User {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String role;
    private String locationId;

    @DynamoDbPartitionKey
    public String getEmail(){
        return email;
    }

}