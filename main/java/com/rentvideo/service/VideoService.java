package com.rentvideo.service;

import com.rentvideo.model.Video;
import java.util.List;

public interface VideoService {
    Video createVideo(Video video);
    List<Video> getAllVideos();
    List<Video> getAvailableVideos();
    Video getVideoById(Long id);
    Video updateVideo(Long id, Video video);
    void deleteVideo(Long id);
}
