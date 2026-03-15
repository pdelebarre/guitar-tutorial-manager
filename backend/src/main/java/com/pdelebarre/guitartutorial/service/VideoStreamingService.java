package com.pdelebarre.guitartutorial.service;

import com.pdelebarre.guitartutorial.config.TutorialsConfig;
import com.pdelebarre.guitartutorial.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.core.io.support.ResourceRegion;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRange;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VideoStreamingService {

    private static final long CHUNK_SIZE = 1024 * 1024L; // 1 MB

    private final TutorialsConfig tutorialsConfig;

    public ResourceRegion getVideoRegion(String slug, String videoPath, HttpHeaders headers) {
        Path fullPath = Paths.get(tutorialsConfig.getTutorialsPath()).resolve(videoPath).normalize();
        log.debug("Streaming video: slug={}, path={}", slug, fullPath);

        UrlResource video;
        try {
            video = new UrlResource(fullPath.toUri());
        } catch (MalformedURLException e) {
            throw new ResourceNotFoundException("Invalid video path: " + videoPath);
        }

        if (!video.exists() || !video.isReadable()) {
            throw new ResourceNotFoundException("Video file not found: " + videoPath);
        }

        long contentLength;
        try {
            contentLength = video.contentLength();
        } catch (IOException e) {
            throw new ResourceNotFoundException("Cannot read video file: " + videoPath);
        }

        List<HttpRange> ranges = headers.getRange();
        if (!ranges.isEmpty()) {
            HttpRange range = ranges.get(0);
            long start = range.getRangeStart(contentLength);
            long end = range.getRangeEnd(contentLength);
            long rangeLength = Math.min(CHUNK_SIZE, end - start + 1);
            log.debug("Range request: {}-{}/{}, serving {} bytes", start, end, contentLength, rangeLength);
            return new ResourceRegion(video, start, rangeLength);
        } else {
            long rangeLength = Math.min(CHUNK_SIZE, contentLength);
            log.debug("No range header, serving first {} bytes of {}", rangeLength, contentLength);
            return new ResourceRegion(video, 0, rangeLength);
        }
    }

    public Resource getSubtitleResource(String srtPath) {
        Path fullPath = Paths.get(tutorialsConfig.getTutorialsPath()).resolve(srtPath).normalize();
        log.debug("Resolving subtitle resource: {}", fullPath);
        return resolveFileResource(fullPath, "Subtitle file not found: " + srtPath);
    }

    public Resource getPdfResource(String pdfPath) {
        Path fullPath = Paths.get(tutorialsConfig.getTutorialsPath()).resolve(pdfPath).normalize();
        log.debug("Resolving PDF resource: {}", fullPath);
        return resolveFileResource(fullPath, "PDF file not found: " + pdfPath);
    }

    private Resource resolveFileResource(Path fullPath, String notFoundMessage) {
        UrlResource resource;
        try {
            resource = new UrlResource(fullPath.toUri());
        } catch (MalformedURLException e) {
            throw new ResourceNotFoundException(notFoundMessage);
        }
        if (!resource.exists() || !resource.isReadable()) {
            throw new ResourceNotFoundException(notFoundMessage);
        }
        return resource;
    }
}
