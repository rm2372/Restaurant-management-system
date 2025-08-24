package com.epam.edai.run8.team14.dto.Auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = false)
public class SignUpRequestDto {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
}