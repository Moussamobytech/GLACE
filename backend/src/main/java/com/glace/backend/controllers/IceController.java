package com.glace.backend.controllers;

import com.glace.backend.models.IceAvailability;
import com.glace.backend.models.User;
import com.glace.backend.payload.response.MessageResponse;
import com.glace.backend.repositories.IceAvailabilityRepository;
import com.glace.backend.repositories.UserRepository;
import com.glace.backend.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/ice")
public class IceController {
    @Autowired
    IceAvailabilityRepository iceRepository;

    @Autowired
    UserRepository userRepository;

    // Client and Seller can view all available ice
    @GetMapping("/available")
    public ResponseEntity<List<IceAvailability>> getAvailableIce() {
        return ResponseEntity.ok(iceRepository.findByIsAvailableTrue());
    }

    // Seller updates their location
    @PostMapping("/location")
    @PreAuthorize("hasRole('ROLE_SELLER')")
    public ResponseEntity<?> updateLocation(@RequestParam Double latitude, @RequestParam Double longitude) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User seller = userRepository.findById(userDetails.getId()).orElse(null);
        if (seller != null) {
            seller.setLatitude(latitude);
            seller.setLongitude(longitude);
            userRepository.save(seller);
            return ResponseEntity.ok(new MessageResponse("Location updated successfully!"));
        }
        return ResponseEntity.badRequest().body(new MessageResponse("User not found!"));
    }

    // Seller goes offline (hide from map)
    @PostMapping("/offline")
    @PreAuthorize("hasRole('ROLE_SELLER')")
    public ResponseEntity<?> goOffline() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User seller = userRepository.findById(userDetails.getId()).orElse(null);
        if (seller != null) {
            seller.setLatitude(null);
            seller.setLongitude(null);
            userRepository.save(seller);
            return ResponseEntity.ok(new MessageResponse("User went offline!"));
        }
        return ResponseEntity.badRequest().body(new MessageResponse("User not found!"));
    }

    // Seller updates ice availability
    @PostMapping("/status")
    @PreAuthorize("hasRole('ROLE_SELLER')")
    public ResponseEntity<?> updateIceStatus(@RequestParam String iceType, @RequestParam boolean isAvailable) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User seller = userRepository.findById(userDetails.getId()).orElse(null);
        if (seller != null) {
            Optional<IceAvailability> existingIce = iceRepository.findBySellerAndIceType(seller, iceType);
            if (existingIce.isPresent()) {
                IceAvailability ice = existingIce.get();
                ice.setAvailable(isAvailable);
                iceRepository.save(ice);
            } else {
                IceAvailability ice = new IceAvailability();
                ice.setSeller(seller);
                ice.setIceType(iceType);
                ice.setAvailable(isAvailable);
                iceRepository.save(ice);
            }
            return ResponseEntity.ok(new MessageResponse("Ice status updated successfully!"));
        }
        return ResponseEntity.badRequest().body(new MessageResponse("User not found!"));
    }

    // Get specific seller ice status
    @GetMapping("/my-status")
    @PreAuthorize("hasRole('ROLE_SELLER')")
    public ResponseEntity<List<IceAvailability>> getMyIceStatus() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User seller = userRepository.findById(userDetails.getId()).orElse(null);
        if (seller != null) {
            return ResponseEntity.ok(iceRepository.findBySeller(seller));
        }
        return ResponseEntity.badRequest().build();
    }
}
