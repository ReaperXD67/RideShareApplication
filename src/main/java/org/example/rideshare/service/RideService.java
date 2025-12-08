package org.example.rideshare.service;

import org.example.rideshare.dto.CreateRideRequest;
import org.example.rideshare.exception.BadRequestException;
import org.example.rideshare.exception.NotFoundException;
import org.example.rideshare.model.Ride;
import org.example.rideshare.model.User;
import org.example.rideshare.repository.RideRepository;
import org.example.rideshare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RideService {

    @Autowired
    private RideRepository rideRepository;

    @Autowired
    private UserRepository userRepository;

    public Ride createRide(CreateRideRequest request) {
        User currentUser = getCurrentUser();
        if (!"ROLE_USER".equals(currentUser.getRole())) {
            throw new BadRequestException("Only USERs can create rides");
        }

        Ride ride = new Ride();
        ride.setUserId(currentUser.getId());
        ride.setPickupLocation(request.getPickupLocation());
        ride.setDropLocation(request.getDropLocation());
        ride.setStatus(Ride.Status.REQUESTED.name());
        ride.setCreatedAt(LocalDateTime.now());

        return rideRepository.save(ride);
    }

    public List<Ride> getMyRides() {
        User currentUser = getCurrentUser();
        return rideRepository.findByUserId(currentUser.getId());
    }

    public List<Ride> getAvailableRides() {
        return rideRepository.findByStatus(Ride.Status.REQUESTED.name());
    }

    public Ride acceptRide(String rideId) {
        User driver = getCurrentUser();
        if (!"ROLE_DRIVER".equals(driver.getRole())) {
            throw new BadRequestException("Only DRIVERs can accept rides");
        }

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!Ride.Status.REQUESTED.name().equals(ride.getStatus())) {
            throw new BadRequestException("Ride is not in REQUESTED state");
        }

        ride.setDriverId(driver.getId());
        ride.setStatus(Ride.Status.ACCEPTED.name());

        return rideRepository.save(ride);
    }

    public Ride completeRide(String rideId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        // Ensure the current user is either the driver or the passenger of the ride
        User currentUser = getCurrentUser();
        boolean isDriver = currentUser.getId().equals(ride.getDriverId());
        boolean isPassenger = currentUser.getId().equals(ride.getUserId());

        if (!isDriver && !isPassenger) {
            throw new BadRequestException("Not authorized to complete this ride");
        }

        if (!Ride.Status.ACCEPTED.name().equals(ride.getStatus())) {
            throw new BadRequestException("Ride is not in ACCEPTED state");
        }

        ride.setStatus(Ride.Status.COMPLETED.name());
        return rideRepository.save(ride);
    }

    private User getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            String username = ((UserDetails) principal).getUsername();
            return userRepository.findByUsername(username)
                    .orElseThrow(() -> new NotFoundException("User not found"));
        }
        throw new BadRequestException("No authenticated user");
    }
}
