package com.rentvideo.controller;

import com.rentvideo.model.Rental;
import com.rentvideo.model.User;
import com.rentvideo.service.RentalService;
import com.rentvideo.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalService rentalService;
    private final UserService userService;

    public RentalController(RentalService rentalService, UserService userService) {
        this.rentalService = rentalService;
        this.userService = userService;
    }

    @PostMapping("/{videoId}/rent")
    public ResponseEntity<Rental> rentVideo(
            @PathVariable Long videoId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.getUserByEmail(userDetails.getUsername());
        Rental rental = rentalService.rentVideo(user.getId(), videoId);
        return ResponseEntity.ok(rental);
    }

    @PostMapping("/{rentalId}/return")
    public ResponseEntity<Rental> returnVideo(
            @PathVariable Long rentalId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.getUserByEmail(userDetails.getUsername());
        Rental rental = rentalService.returnVideo(rentalId);
        return ResponseEntity.ok(rental);
    }

    @GetMapping("/my-rentals")
    public ResponseEntity<List<Rental>> getMyRentals(
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.getUserByEmail(userDetails.getUsername());
        return ResponseEntity.ok(rentalService.getUserRentals(user.getId()));
    }

    @GetMapping("/active")
    public ResponseEntity<List<Rental>> getActiveRentals(
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.getUserByEmail(userDetails.getUsername());
        return ResponseEntity.ok(rentalService.getActiveUserRentals(user.getId()));
    }
}
