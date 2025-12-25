package com.rentvideo.service.impl;

import com.rentvideo.model.Video;
import com.rentvideo.repository.VideoRepository;
import com.rentvideo.service.VideoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VideoServiceImpl implements VideoService {
    
    private final VideoRepository videoRepository;
    
    @Override
    public Video createVideo(Video video) {
        return videoRepository.save(video);
    }
    
    @Override
    public List<Video> getAllVideos() {
        return videoRepository.findAll();
    }
    
    @Override
    public List<Video> getAvailableVideos() {
        return videoRepository.findByAvailabilityStatusTrue();
    }
    
    @Override
    public Video getVideoById(Long id) {
        return videoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));
    }
    
    @Override
    public Video updateVideo(Long id, Video videoDetails) {
        Video video = getVideoById(id);
        video.setTitle(videoDetails.getTitle());
        video.setDirector(videoDetails.getDirector());
        video.setGenre(videoDetails.getGenre());
        video.setAvailabilityStatus(videoDetails.getAvailabilityStatus());
        return videoRepository.save(video);
    }
    
    @Override
    public void deleteVideo(Long id) {
        if (!videoRepository.existsById(id)) {
            throw new IllegalArgumentException("Video not found");
        }
        videoRepository.deleteById(id);
    }
}
