package com.glace.backend.controllers;

import com.glace.backend.models.User;
import com.glace.backend.payload.request.ProfileUpdateRequest;
import com.glace.backend.payload.response.MessageResponse;
import com.glace.backend.payload.response.UserProfileResponse;
import com.glace.backend.repositories.UserRepository;
import com.glace.backend.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    UserRepository userRepository;

    @GetMapping("/profile")
    public ResponseEntity<?> getUserProfile() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userRepository.findById(userDetails.getId()).orElse(null);
        if (user != null) {
            return ResponseEntity.ok(new UserProfileResponse(
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhoneNumber(),
                user.getRole()
            ));
        }
        return ResponseEntity.badRequest().body(new MessageResponse("User not found"));
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody ProfileUpdateRequest request) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userRepository.findById(userDetails.getId()).orElse(null);
        if (user != null) {
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            user.setPhoneNumber(request.getPhoneNumber());
            userRepository.save(user);
            return ResponseEntity.ok(new MessageResponse("Profile updated successfully"));
        }
        return ResponseEntity.badRequest().body(new MessageResponse("User not found"));
    }
}
