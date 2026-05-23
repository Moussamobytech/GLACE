package com.glace.backend.controllers;

import com.glace.backend.models.User;
import com.glace.backend.models.IceAvailability;
import com.glace.backend.payload.request.LoginRequest;
import com.glace.backend.payload.request.SignupRequest;
import com.glace.backend.payload.response.JwtResponse;
import com.glace.backend.payload.response.MessageResponse;
import com.glace.backend.repositories.UserRepository;
import com.glace.backend.repositories.IceAvailabilityRepository;
import com.glace.backend.security.JwtUtils;
import com.glace.backend.security.UserDetailsImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    IceAvailabilityRepository iceAvailabilityRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);
        
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();    

        return ResponseEntity.ok(new JwtResponse(jwt, userDetails.getId(), userDetails.getUsername(), userDetails.getFirstName(), userDetails.getAuthorities().iterator().next().getAuthority()));
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Username is already taken!"));
        }

        User user = new User();
        user.setUsername(signUpRequest.getUsername());
        user.setPassword(encoder.encode(signUpRequest.getPassword()));
        user.setFirstName(signUpRequest.getFirstName());
        user.setLastName(signUpRequest.getLastName());
        user.setPhoneNumber(signUpRequest.getPhoneNumber());
        
        String role = signUpRequest.getRole() != null ? signUpRequest.getRole() : "ROLE_CLIENT";
        user.setRole(role);

        User savedUser = userRepository.save(user);

        // Si l'utilisateur est un vendeur, on initialise les types de glaces qu'il a sélectionnés
        if ("ROLE_SELLER".equals(role) && signUpRequest.getSoldIceTypes() != null) {
            for (String type : signUpRequest.getSoldIceTypes()) {
                IceAvailability ice = new IceAvailability();
                ice.setSeller(savedUser);
                ice.setIceType(type);
                ice.setAvailable(false);
                iceAvailabilityRepository.save(ice);
            }
        }

        return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
    }
}
