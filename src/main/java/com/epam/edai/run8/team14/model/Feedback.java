package com.epam.edai.run8.team14.model;

//

//import jakarta.persistence.Entity;

//import jakarta.persistence.GeneratedValue;

//import jakarta.persistence.GenerationType;

//import jakarta.persistence.Id;

//import lombok.Data;

//

//@Data

//@Entity

//public class Feedback {

//    @Id

//    @GeneratedValue(strategy = GenerationType.IDENTITY)

//    private Long id;

//    private String rate;

//    private String comment;

//    private String userName;

//    private String locationId;

//}



import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

/**

 * Feedback entity mapped to DynamoDB with Lombok for cleaner code.

 */

@DynamoDbBean

@Data

@NoArgsConstructor

@AllArgsConstructor

public class Feedback {

    private String id;

    private String locationId;

    private String type;

    private double rate;

    private String comment;

    private String userName;

    private String userAvatarUrl;

    private String date;

    /**

     * Partition key for the DynamoDB table.

     *

     * @return Unique identifier for the feedback

     */

    @DynamoDbPartitionKey

    public String getId() {

        return id;

    }

}
