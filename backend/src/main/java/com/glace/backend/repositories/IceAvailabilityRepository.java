package com.glace.backend.repositories;

import com.glace.backend.models.IceAvailability;
import com.glace.backend.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IceAvailabilityRepository extends JpaRepository<IceAvailability, Long> {
    List<IceAvailability> findByIsAvailableTrue();
    Optional<IceAvailability> findBySellerAndIceType(User seller, String iceType);
    List<IceAvailability> findBySeller(User seller);
}
