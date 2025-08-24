package com.epam.edai.run8.team14.dto.Location;


import lombok.AllArgsConstructor;

import lombok.Data;

@Data

@AllArgsConstructor

public class FeedbackDTO {

    private String id;

    private String rate;

    private String comment;

    private String userName;

    private String userAvatarUrl;

    private String date;

    private String type;

    private String locationId;

}

