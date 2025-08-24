package com.epam.edai.run8.team14.controller;

import com.epam.edai.run8.team14.dto.Auth.SignInRequestDto;
import com.epam.edai.run8.team14.dto.Auth.SignUpRequestDto;
import com.epam.edai.run8.team14.service.Auth.UserServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@CrossOrigin(
        origins = "*",
        allowedHeaders = {
                "Content-Type",
                "X-Amz-Date",
                "Authorization",
                "X-Api-Key",
                "X-Amz-Security-Token"
        },
        methods = {
                RequestMethod.GET,
                RequestMethod.PUT,
                RequestMethod.POST,
                RequestMethod.DELETE,
                RequestMethod.OPTIONS
        }
)
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserServiceImpl userServiceImpl;

    @PostMapping("/sign-up")
    public ResponseEntity<Map<String,String>> signUp(@RequestBody @Valid SignUpRequestDto requestDto) throws Exception {
        return userServiceImpl.registerUser(requestDto);
    }

    @PostMapping("/sign-in")
    public ResponseEntity<?> signIn(@RequestBody SignInRequestDto requestDto) throws Exception {
            return userServiceImpl.signIn(requestDto);
    }

}