package com.pdelebarre.guitartutorial.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pdelebarre.guitartutorial.dto.SongDto;
import com.pdelebarre.guitartutorial.entity.Song;
import com.pdelebarre.guitartutorial.exception.ResourceNotFoundException;
import com.pdelebarre.guitartutorial.repository.SongRepository;
import com.pdelebarre.guitartutorial.service.SongService;
import com.pdelebarre.guitartutorial.service.VideoStreamingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourceRegion;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SongController.class)
class SongControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SongService songService;

    @MockBean
    private VideoStreamingService videoStreamingService;

    @MockBean
    private SongRepository songRepository;

    @TempDir
    Path tempDir;

    private SongDto buildSongDto(Long id, String slug, String title, String artist) {
        return SongDto.builder()
                .id(id)
                .slug(slug)
                .title(title)
                .artist(artist)
                .videoPath(slug + "/video.mp4")
                .hasSrt(true)
                .hasPdf(true)
                .genre("Rock")
                .durationSeconds(240)
                .build();
    }

    @Test
    void testGetAllSongs_returnsOkWithSongList() throws Exception {
        SongDto song1 = buildSongDto(1L, "wonderwall", "Wonderwall", "Oasis");
        SongDto song2 = buildSongDto(2L, "hotel-california", "Hotel California", "Eagles");
        when(songService.getAllSongs()).thenReturn(Arrays.asList(song1, song2));

        mockMvc.perform(get("/api/songs/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].slug").value("wonderwall"))
                .andExpect(jsonPath("$.data[1].slug").value("hotel-california"));
    }

    @Test
    void testGetAllSongs_returnsEmptyList_whenNoSongs() throws Exception {
        when(songService.getAllSongs()).thenReturn(List.of());

        mockMvc.perform(get("/api/songs/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(0)));
    }

    @Test
    void testGetSongBySlug_returnsOk_whenFound() throws Exception {
        SongDto song = buildSongDto(1L, "wonderwall", "Wonderwall", "Oasis");
        when(songService.getSongBySlug("wonderwall")).thenReturn(song);

        mockMvc.perform(get("/api/songs/wonderwall"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.slug").value("wonderwall"))
                .andExpect(jsonPath("$.data.title").value("Wonderwall"));
    }

    @Test
    void testGetSongBySlug_returns404_whenNotFound() throws Exception {
        when(songService.getSongBySlug("nonexistent"))
                .thenThrow(new ResourceNotFoundException("Song not found with slug: nonexistent"));

        mockMvc.perform(get("/api/songs/nonexistent"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value(containsString("nonexistent")));
    }

    @Test
    void testScanDirectory_returnsOkWithCount() throws Exception {
        when(songService.scanTutorialsDirectory()).thenReturn(5);

        mockMvc.perform(post("/api/songs/scan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(5))
                .andExpect(jsonPath("$.message").value("Scanned 5 songs"));
    }

    @Test
    void testScanDirectory_returnsZero_whenNoSongsFound() throws Exception {
        when(songService.scanTutorialsDirectory()).thenReturn(0);

        mockMvc.perform(post("/api/songs/scan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(0))
                .andExpect(jsonPath("$.message").value("Scanned 0 songs"));
    }

    @Test
    void testSearchSongs_returnsMatchingSongs() throws Exception {
        SongDto song = buildSongDto(1L, "wonderwall", "Wonderwall", "Oasis");
        when(songService.searchSongs("wonder")).thenReturn(List.of(song));

        mockMvc.perform(get("/api/songs/search").param("q", "wonder"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].title").value("Wonderwall"));
    }

    @Test
    void testSearchSongs_returnsEmpty_whenNoMatch() throws Exception {
        when(songService.searchSongs("xyz123")).thenReturn(List.of());

        mockMvc.perform(get("/api/songs/search").param("q", "xyz123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(0)));
    }

    @Test
    void testStreamVideo_returnsPartialContent() throws Exception {
        Path videoFile = tempDir.resolve("video.mp4");
        Files.write(videoFile, "fake video content for streaming test".getBytes());

        Song song = Song.builder()
                .id(1L)
                .slug("wonderwall")
                .videoPath("wonderwall/video.mp4")
                .build();

        when(songRepository.findBySlug("wonderwall")).thenReturn(Optional.of(song));
        Resource resource = new FileSystemResource(videoFile);
        ResourceRegion region = new ResourceRegion(resource, 0, Math.min(1024 * 1024L, videoFile.toFile().length()));
        when(videoStreamingService.getVideoRegion(eq("wonderwall"), eq("wonderwall/video.mp4"), any(HttpHeaders.class)))
                .thenReturn(region);

        mockMvc.perform(get("/api/songs/wonderwall/stream"))
                .andExpect(status().isPartialContent());
    }

    @Test
    void testStreamVideo_returns404_whenSongNotFound() throws Exception {
        when(songRepository.findBySlug("nonexistent"))
                .thenThrow(new ResourceNotFoundException("Song not found with slug: nonexistent"));

        mockMvc.perform(get("/api/songs/nonexistent/stream"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testStreamVideo_webmMediaType() throws Exception {
        Path videoFile = tempDir.resolve("video.webm");
        Files.write(videoFile, "fake webm content".getBytes());

        Song song = Song.builder()
                .id(1L)
                .slug("test-song")
                .videoPath("test-song/video.webm")
                .build();

        when(songRepository.findBySlug("test-song")).thenReturn(Optional.of(song));
        Resource resource = new FileSystemResource(videoFile);
        ResourceRegion region = new ResourceRegion(resource, 0, videoFile.toFile().length());
        when(videoStreamingService.getVideoRegion(eq("test-song"), eq("test-song/video.webm"), any(HttpHeaders.class)))
                .thenReturn(region);

        mockMvc.perform(get("/api/songs/test-song/stream"))
                .andExpect(status().isPartialContent())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("video/webm")));
    }

    @Test
    void testStreamVideo_mkvMediaType() throws Exception {
        Path videoFile = tempDir.resolve("video.mkv");
        Files.write(videoFile, "fake mkv content".getBytes());

        Song song = Song.builder()
                .id(1L)
                .slug("test-song")
                .videoPath("test-song/video.mkv")
                .build();

        when(songRepository.findBySlug("test-song")).thenReturn(Optional.of(song));
        Resource resource = new FileSystemResource(videoFile);
        ResourceRegion region = new ResourceRegion(resource, 0, videoFile.toFile().length());
        when(videoStreamingService.getVideoRegion(eq("test-song"), eq("test-song/video.mkv"), any(HttpHeaders.class)))
                .thenReturn(region);

        mockMvc.perform(get("/api/songs/test-song/stream"))
                .andExpect(status().isPartialContent())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("video/x-matroska")));
    }

    @Test
    void testGetSubtitle_returnsOk() throws Exception {
        Path srtFile = tempDir.resolve("subtitle.srt");
        Files.write(srtFile, "1\n00:00:01,000 --> 00:00:02,000\nHello world\n".getBytes());

        Song song = Song.builder()
                .id(1L)
                .slug("wonderwall")
                .srtPath("wonderwall/subtitle.srt")
                .build();

        when(songRepository.findBySlug("wonderwall")).thenReturn(Optional.of(song));
        Resource resource = new FileSystemResource(srtFile);
        when(videoStreamingService.getSubtitleResource("wonderwall/subtitle.srt")).thenReturn(resource);

        mockMvc.perform(get("/api/songs/wonderwall/subtitle"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("text/plain")));
    }

    @Test
    void testGetSubtitle_returns404_whenSongNotFound() throws Exception {
        when(songRepository.findBySlug("nonexistent"))
                .thenThrow(new ResourceNotFoundException("Song not found with slug: nonexistent"));

        mockMvc.perform(get("/api/songs/nonexistent/subtitle"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetTablature_returnsOk() throws Exception {
        Path pdfFile = tempDir.resolve("tablature.pdf");
        Files.write(pdfFile, "%PDF-1.4 fake pdf content".getBytes());

        Song song = Song.builder()
                .id(1L)
                .slug("wonderwall")
                .pdfPath("wonderwall/tablature.pdf")
                .build();

        when(songRepository.findBySlug("wonderwall")).thenReturn(Optional.of(song));
        Resource resource = new FileSystemResource(pdfFile);
        when(videoStreamingService.getPdfResource("wonderwall/tablature.pdf")).thenReturn(resource);

        mockMvc.perform(get("/api/songs/wonderwall/tablature"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("application/pdf")));
    }

    @Test
    void testGetTablature_returns404_whenSongNotFound() throws Exception {
        when(songRepository.findBySlug("nonexistent"))
                .thenThrow(new ResourceNotFoundException("Song not found with slug: nonexistent"));

        mockMvc.perform(get("/api/songs/nonexistent/tablature"))
                .andExpect(status().isNotFound());
    }
}
