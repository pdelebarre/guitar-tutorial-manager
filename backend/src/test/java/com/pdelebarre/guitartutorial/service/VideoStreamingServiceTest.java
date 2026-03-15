package com.pdelebarre.guitartutorial.service;

import com.pdelebarre.guitartutorial.config.TutorialsConfig;
import com.pdelebarre.guitartutorial.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourceRegion;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRange;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VideoStreamingServiceTest {

    @Mock
    private TutorialsConfig tutorialsConfig;

    @InjectMocks
    private VideoStreamingService videoStreamingService;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        when(tutorialsConfig.getTutorialsPath()).thenReturn(tempDir.toString());
    }

    @Test
    void testGetVideoRegion_noRangeHeader_returnsFirstChunk() throws IOException {
        Path videoFile = tempDir.resolve("video.mp4");
        // Write enough bytes to be meaningful
        byte[] content = new byte[2048];
        Files.write(videoFile, content);

        HttpHeaders headers = new HttpHeaders();
        ResourceRegion region = videoStreamingService.getVideoRegion("test-slug", "video.mp4", headers);

        assertThat(region).isNotNull();
        assertThat(region.getPosition()).isEqualTo(0L);
        // Should be min(1MB, fileSize)
        assertThat(region.getCount()).isEqualTo(2048L);
    }

    @Test
    void testGetVideoRegion_withRangeHeader_returnsCorrectRegion() throws IOException {
        Path videoFile = tempDir.resolve("video.mp4");
        byte[] content = new byte[10 * 1024 * 1024]; // 10 MB
        Files.write(videoFile, content);

        HttpHeaders headers = new HttpHeaders();
        headers.setRange(List.of(HttpRange.createByteRange(0, 1023)));

        ResourceRegion region = videoStreamingService.getVideoRegion("test-slug", "video.mp4", headers);

        assertThat(region).isNotNull();
        assertThat(region.getPosition()).isEqualTo(0L);
        // rangeLength = min(1MB, end - start + 1) = min(1MB, 1024) = 1024
        assertThat(region.getCount()).isEqualTo(1024L);
    }

    @Test
    void testGetVideoRegion_withRangeHeaderMidFile_returnsCorrectOffset() throws IOException {
        Path videoFile = tempDir.resolve("video.mp4");
        byte[] content = new byte[5 * 1024 * 1024]; // 5 MB
        Files.write(videoFile, content);

        long start = 1024 * 1024L; // 1 MB offset
        long end = 2 * 1024 * 1024L - 1; // 2 MB - 1
        HttpHeaders headers = new HttpHeaders();
        headers.setRange(List.of(HttpRange.createByteRange(start, end)));

        ResourceRegion region = videoStreamingService.getVideoRegion("test-slug", "video.mp4", headers);

        assertThat(region).isNotNull();
        assertThat(region.getPosition()).isEqualTo(start);
    }

    @Test
    void testGetVideoRegion_fileNotFound_throwsException() {
        HttpHeaders headers = new HttpHeaders();

        assertThatThrownBy(() ->
                videoStreamingService.getVideoRegion("test-slug", "nonexistent/video.mp4", headers))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Video file not found");
    }

    @Test
    void testGetVideoRegion_noRangeHeader_smallFileLessThanChunkSize() throws IOException {
        Path videoFile = tempDir.resolve("small.mp4");
        byte[] content = "small video content".getBytes();
        Files.write(videoFile, content);

        HttpHeaders headers = new HttpHeaders();
        ResourceRegion region = videoStreamingService.getVideoRegion("test-slug", "small.mp4", headers);

        assertThat(region).isNotNull();
        assertThat(region.getPosition()).isEqualTo(0L);
        assertThat(region.getCount()).isEqualTo(content.length);
    }

    @Test
    void testGetSubtitleResource_returnsResource_whenFileExists() throws IOException {
        Path srtFile = tempDir.resolve("subtitle.srt");
        Files.write(srtFile, "1\n00:00:01,000 --> 00:00:02,000\nHello\n".getBytes());

        Resource resource = videoStreamingService.getSubtitleResource("subtitle.srt");

        assertThat(resource).isNotNull();
        assertThat(resource.exists()).isTrue();
        assertThat(resource.isReadable()).isTrue();
    }

    @Test
    void testGetSubtitleResource_throwsException_whenFileNotFound() {
        assertThatThrownBy(() ->
                videoStreamingService.getSubtitleResource("nonexistent/subtitle.srt"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Subtitle file not found");
    }

    @Test
    void testGetPdfResource_returnsResource_whenFileExists() throws IOException {
        Path pdfFile = tempDir.resolve("tablature.pdf");
        Files.write(pdfFile, "%PDF-1.4 fake pdf content".getBytes());

        Resource resource = videoStreamingService.getPdfResource("tablature.pdf");

        assertThat(resource).isNotNull();
        assertThat(resource.exists()).isTrue();
        assertThat(resource.isReadable()).isTrue();
    }

    @Test
    void testGetPdfResource_throwsException_whenFileNotFound() {
        assertThatThrownBy(() ->
                videoStreamingService.getPdfResource("nonexistent/tablature.pdf"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("PDF file not found");
    }

    @Test
    void testGetSubtitleResource_inSubdirectory() throws IOException {
        Path songDir = tempDir.resolve("wonderwall");
        Files.createDirectories(songDir);
        Path srtFile = songDir.resolve("subtitle.srt");
        Files.write(srtFile, "1\n00:00:01,000 --> 00:00:02,000\nHello\n".getBytes());

        Resource resource = videoStreamingService.getSubtitleResource("wonderwall/subtitle.srt");

        assertThat(resource).isNotNull();
        assertThat(resource.exists()).isTrue();
    }

    @Test
    void testGetPdfResource_inSubdirectory() throws IOException {
        Path songDir = tempDir.resolve("wonderwall");
        Files.createDirectories(songDir);
        Path pdfFile = songDir.resolve("tablature.pdf");
        Files.write(pdfFile, "%PDF-1.4 fake".getBytes());

        Resource resource = videoStreamingService.getPdfResource("wonderwall/tablature.pdf");

        assertThat(resource).isNotNull();
        assertThat(resource.exists()).isTrue();
    }
}
