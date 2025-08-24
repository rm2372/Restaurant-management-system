package com.epam.edai.run8.team14.dto.Feedback;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackResponse {
    private String id;
    private String locationId;
    private String type;
    private Double rate;
    private String comment;
    private String userName;
    private String userAvatarUrl;
    private String date;
}