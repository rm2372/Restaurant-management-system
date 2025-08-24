package com.epam.edai.run8.team14.service.Auth;

import com.epam.edai.run8.team14.dto.Auth.ResponseDto;

import com.epam.edai.run8.team14.dto.Auth.SignInRequestDto;

import com.epam.edai.run8.team14.dto.Auth.SignUpRequestDto;

import com.epam.edai.run8.team14.model.User;

import com.epam.edai.run8.team14.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatusCode;

import org.springframework.http.ResponseEntity;

import org.springframework.security.authentication.AuthenticationManager;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.Authentication;

import org.springframework.security.core.AuthenticationException;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;

import java.util.HashMap;

import java.util.List;

import java.util.Map;

@Service

@RequiredArgsConstructor

public class    UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final AuthenticationManager authenticationManager;

    private final TokenService tokenService;

    private final PasswordEncoder passwordEncoder;

    private final AuthValidationService validationService;

    @Override

    public ResponseEntity<Map<String, String>> registerUser(SignUpRequestDto requestDto){

        // Determine the validation group dynamically based on the rol

        Map<String, String> response = new HashMap<>();

        if(requestDto.getEmail().isEmpty() || requestDto.getFirstName().isEmpty() || requestDto.getLastName().isEmpty()

                || requestDto.getPassword().isEmpty() ) {

            response.put("message", "Missing required fields: email, firstName, lastName, or password");

            return new ResponseEntity<>(response, HttpStatusCode.valueOf(400));

        }

        List<String> validationErrors = validationService.validateSignUp(requestDto);

        // If there are validation errors, throw an exception or return a meaningful response

        if (!validationErrors.isEmpty()) {

            response.put("message", String.join(", ", validationErrors));

            return new ResponseEntity<>(response, HttpStatusCode.valueOf(400));

        }

        if(userRepository.existsByEmail(requestDto.getEmail()) && userRepository.roleByEmail(requestDto.getEmail())!=null){

            response.put("message", "A user with this email address already exists");

            return new ResponseEntity<>(response, HttpStatusCode.valueOf(409));

        }

        User user=new User();

        user.setEmail(requestDto.getEmail());

        user.setFirstName(requestDto.getFirstName());

        user.setLastName(requestDto.getLastName());

        user.setPassword(passwordEncoder.encode(requestDto.getPassword()));

        if (!userRepository.existsByEmail(requestDto.getEmail())) {

            user.setRole("Customer");

        } else {

            user.setRole("Waiter");

        }

        userRepository.save(user);

        response.put("message", "User registered successfully");

        return new ResponseEntity<>(response, HttpStatusCode.valueOf(201));

    }

    @Override

    public ResponseEntity<?> signIn(SignInRequestDto requestDto) throws Exception {

        String email= requestDto.getEmail();

        String password=requestDto.getPassword();

        Map<String, String> response = new HashMap<>();

        if (email.isEmpty() ||password.isEmpty()) {

            response.put("message", "Missing required fields: email or password");

            return new ResponseEntity<>(response, HttpStatusCode.valueOf(400));

        }

        List<String> validationErrors = validationService.validateSignIn(requestDto);

        // If there are validation errors, throw an exception or return a meaningful response

        if (!validationErrors.isEmpty()) {

            response.put("message", String.join(", ", validationErrors));

            return new ResponseEntity<>(response, HttpStatusCode.valueOf(401));

        }

        User user=userRepository.findByEmail(email);

        try {

            Authentication authentication = authenticationManager.authenticate(

                    new UsernamePasswordAuthenticationToken(email, password));

            ResponseDto responseDto=new ResponseDto();

            responseDto.setName(user.getFirstName()+" "+user.getLastName());

            responseDto.setToken(tokenService.generateToken(authentication,user.getRole()));

            responseDto.setRole(user.getRole());

            if(user.getLocationId()!=null) responseDto.setLocationId(user.getLocationId());

            return new ResponseEntity<>(responseDto,HttpStatusCode.valueOf(200));

        }

        catch (AuthenticationException e){

            response.put("message", "Invalid email or password");

            return new ResponseEntity<>(response, HttpStatusCode.valueOf(401));

        }


    }

}
