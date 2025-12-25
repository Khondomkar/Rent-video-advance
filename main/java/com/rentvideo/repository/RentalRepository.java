package com.rentvideo.repository;

import com.rentvideo.model.Rental;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {
    List<Rental> findByUserId(Long userId);
    List<Rental> findByUserIdAndReturnDateIsNull(Long userId);
    List<Rental> findByVideoId(Long videoId);
}