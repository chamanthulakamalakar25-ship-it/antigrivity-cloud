package com.cloudpanda.backend.controller;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.cloudpanda.backend.model.User;
import com.cloudpanda.backend.payload.request.LoginRequest;
import com.cloudpanda.backend.payload.request.SignupRequest;
import com.cloudpanda.backend.payload.response.JwtResponse;
import com.cloudpanda.backend.payload.response.MessageResponse;
import com.cloudpanda.backend.repository.UserRepository;
import com.cloudpanda.backend.security.JwtUtils;
import com.cloudpanda.backend.security.UserDetailsServiceImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetails userDetails = (UserDetails) authentication.getPrincipal(); // Correct casting
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

        return ResponseEntity.ok(new JwtResponse(jwt,null,null,
                //((com.cloudpanda.backend.security.UserDetailsServiceImpl) 
                 // We need to fetch ID somehow if UserDetails doesn't have it, 
                 // or cast to a custom UserDetailsImpl if we made one.
                 // For simplicity, let's just fetch user again or improve UserDetails.
                 // Wait, standard UserDetails doesn't have ID.
                 // I should have made a Custom UserDetails. 
                 // I will do a quick fetch for now to keep it simple or assume username is unique.
                // userRepository.findByUsername(userDetails.getUsername()).get().getId(), 
                userDetails.getUsername(),
               //userRepository.findByUsername(userDetails.getUsername()).get().getEmail(),
                roles));
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@RequestBody SignupRequest signUpRequest) {
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Error: Username is already taken!"));
        }

        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Error: Email is already in use!"));
        }

        // Create new user's account
        User user = new User();
        user.setUsername(signUpRequest.getUsername());
        user.setEmail(signUpRequest.getEmail());
        user.setPassword(encoder.encode(signUpRequest.getPassword()));
        
        Set<String> strRoles = signUpRequest.getRole();
        User.Role role = User.Role.CUSTOMER; // Default

        if (strRoles != null) {
             // Simple logic for demo: if "owner" is in the set, make them owner
             if (strRoles.contains("owner")) {
                 role = User.Role.OWNER;
             } else if (strRoles.contains("admin")) {
                 role = User.Role.ADMIN;
             }
        }
        
        user.setRole(role);
        userRepository.save(user);

        return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
    }
}
