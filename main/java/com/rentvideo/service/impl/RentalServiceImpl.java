package com.rentvideo.service.impl;

import com.rentvideo.model.Rental;
import com.rentvideo.model.User;
import com.rentvideo.model.Video;
import com.rentvideo.repository.RentalRepository;
import com.rentvideo.service.RentalService;
import com.rentvideo.service.UserService;
import com.rentvideo.service.VideoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RentalServiceImpl implements RentalService {
    
    private final RentalRepository rentalRepository;
    private final UserService userService;
    private final VideoService videoService;
    
    @Override
    @Transactional
    public Rental rentVideo(Long userId, Long videoId) {
        // Check if user exists
        User user = userService.getUserById(userId);
        
        // Check if video exists and is available
        Video video = videoService.getVideoById(videoId);
        if (!video.getAvailabilityStatus()) {
            throw new IllegalArgumentException("Video is not available for rent");
        }
        
        // Check if user already has 2 active rentals
        List<Rental> activeRentals = rentalRepository.findByUserIdAndReturnDateIsNull(userId);
        if (activeRentals.size() >= 2) {
            throw new IllegalArgumentException("User cannot have more than 2 active rentals");
        }
        
        // Create rental
        Rental rental = new Rental();
        rental.setUser(user);
        rental.setVideo(video);
        rental.setRentalDate(LocalDateTime.now());
        rental.setDueDate(LocalDateTime.now().plusDays(7));
        
        // Update video availability
        video.setAvailabilityStatus(false);
        videoService.updateVideo(videoId, video);
        
        return rentalRepository.save(rental);
    }
    
    @Override
    @Transactional
    public Rental returnVideo(Long rentalId) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("Rental not found"));
        
        if (rental.getReturnDate() != null) {
            throw new IllegalArgumentException("Video already returned");
        }
        
        rental.setReturnDate(LocalDateTime.now());
        
        // Update video availability
        Video video = rental.getVideo();
        video.setAvailabilityStatus(true);
        videoService.updateVideo(video.getId(), video);
        
        return rentalRepository.save(rental);
    }
    
    @Override
    public List<Rental> getUserRentals(Long userId) {
        return rentalRepository.findByUserId(userId);
    }
    
    @Override
    public List<Rental> getActiveUserRentals(Long userId) {
        return rentalRepository.findByUserIdAndReturnDateIsNull(userId);
    }
    
    @Override
    public List<Rental> getAllRentals() {
        return rentalRepository.findAll();
    }
}