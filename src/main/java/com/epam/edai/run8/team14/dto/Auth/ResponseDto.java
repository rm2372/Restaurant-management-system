package com.epam.edai.run8.team14.dto.Auth;

import lombok.Data;

@Data
public class ResponseDto {
    private String name;
    private String token;
    private String role;
    private String locationId;
}
