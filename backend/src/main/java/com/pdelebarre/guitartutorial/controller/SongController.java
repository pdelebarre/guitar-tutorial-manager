package com.pdelebarre.guitartutorial.controller;

import com.pdelebarre.guitartutorial.dto.ApiResponse;
import com.pdelebarre.guitartutorial.dto.SongDto;
import com.pdelebarre.guitartutorial.entity.Song;
import com.pdelebarre.guitartutorial.exception.ResourceNotFoundException;
import com.pdelebarre.guitartutorial.repository.SongRepository;
import com.pdelebarre.guitartutorial.service.SongService;
import com.pdelebarre.guitartutorial.service.VideoStreamingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourceRegion;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/songs")
@RequiredArgsConstructor
public class SongController {

    private final SongService songService;
    private final VideoStreamingService videoStreamingService;
    private final SongRepository songRepository;

    @GetMapping("/")
    public ResponseEntity<ApiResponse<List<SongDto>>> getAllSongs() {
        log.debug("GET /api/songs/");
        List<SongDto> songs = songService.getAllSongs();
        return ResponseEntity.ok(ApiResponse.success(songs));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<SongDto>> getSongBySlug(@PathVariable String slug) {
        log.debug("GET /api/songs/{}", slug);
        SongDto song = songService.getSongBySlug(slug);
        return ResponseEntity.ok(ApiResponse.success(song));
    }

    @PostMapping("/scan")
    public ResponseEntity<ApiResponse<Integer>> scanDirectory() {
        log.debug("POST /api/songs/scan");
        int count = songService.scanTutorialsDirectory();
        ApiResponse<Integer> response = ApiResponse.<Integer>builder()
                .data(count)
                .message("Scanned " + count + " songs")
                .success(true)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<SongDto>>> searchSongs(@RequestParam("q") String query) {
        log.debug("GET /api/songs/search?q={}", query);
        List<SongDto> songs = songService.searchSongs(query);
        return ResponseEntity.ok(ApiResponse.success(songs));
    }

    @GetMapping("/{slug}/stream")
    public ResponseEntity<ResourceRegion> streamVideo(
            @PathVariable String slug,
            @RequestHeader HttpHeaders headers) {
        log.debug("GET /api/songs/{}/stream", slug);
        Song song = songRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Song not found with slug: " + slug));
        String videoPath = song.getVideoPath();
        ResourceRegion region = videoStreamingService.getVideoRegion(slug, videoPath, headers);

        String extension = "";
        if (videoPath != null && videoPath.contains(".")) {
            extension = videoPath.substring(videoPath.lastIndexOf('.')).toLowerCase();
        }

        MediaType mediaType;
        switch (extension) {
            case ".webm":
                mediaType = MediaType.parseMediaType("video/webm");
                break;
            case ".mkv":
                mediaType = MediaType.parseMediaType("video/x-matroska");
                break;
            case ".mp4":
            default:
                mediaType = MediaType.parseMediaType("video/mp4");
                break;
        }

        return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                .contentType(mediaType)
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .body(region);
    }

    @GetMapping("/{slug}/subtitle")
    public ResponseEntity<Resource> getSubtitle(@PathVariable String slug) {
        log.debug("GET /api/songs/{}/subtitle", slug);
        Song song = songRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Song not found with slug: " + slug));
        Resource resource = videoStreamingService.getSubtitleResource(song.getSrtPath());
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .body(resource);
    }

    @GetMapping("/{slug}/tablature")
    public ResponseEntity<Resource> getTablature(@PathVariable String slug) {
        log.debug("GET /api/songs/{}/tablature", slug);
        Song song = songRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Song not found with slug: " + slug));
        Resource resource = videoStreamingService.getPdfResource(song.getPdfPath());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .body(resource);
    }
}
