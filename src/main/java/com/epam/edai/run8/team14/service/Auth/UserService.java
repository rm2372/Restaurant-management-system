package com.epam.edai.run8.team14.service.Auth;

import com.epam.edai.run8.team14.dto.Auth.SignInRequestDto;
import com.epam.edai.run8.team14.dto.Auth.SignUpRequestDto;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface UserService {
    ResponseEntity<Map<String,String>> registerUser(SignUpRequestDto requestDto) throws Exception;
    ResponseEntity<?> signIn(SignInRequestDto requestDto) throws Exception;
}
