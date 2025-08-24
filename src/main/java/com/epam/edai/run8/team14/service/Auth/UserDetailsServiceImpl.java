package com.epam.edai.run8.team14.service.Auth;

import com.epam.edai.run8.team14.model.User;
import com.epam.edai.run8.team14.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Try to fetch the user from the Customer repository

        User user = userRepository.findByEmail(email);

        if (user != null) {
            // Customer found, return UserDetails for the Customer
            return buildUserDetails(user.getEmail(), user.getPassword(), user.getRole());
        }
        throw new UsernameNotFoundException("User not found with email: " + email);
    }

    /**
     * Helper method to create a UserDetails object.
     */
    private UserDetails buildUserDetails(String email, String password, String role) {
        return org.springframework.security.core.userdetails.User.withUsername(email)
                .password(password)
                .roles(role) // Spring Security will use this role
                .build();
    }
}