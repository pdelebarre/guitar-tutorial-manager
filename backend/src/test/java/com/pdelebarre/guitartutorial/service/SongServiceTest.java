package com.pdelebarre.guitartutorial.service;

import com.pdelebarre.guitartutorial.config.TutorialsConfig;
import com.pdelebarre.guitartutorial.dto.SongDto;
import com.pdelebarre.guitartutorial.entity.Song;
import com.pdelebarre.guitartutorial.entity.UserPreference;
import com.pdelebarre.guitartutorial.exception.ResourceNotFoundException;
import com.pdelebarre.guitartutorial.repository.SongRepository;
import com.pdelebarre.guitartutorial.repository.UserPreferenceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SongServiceTest {

    @Mock
    private SongRepository songRepository;

    @Mock
    private UserPreferenceRepository userPreferenceRepository;

    @Mock
    private TutorialsConfig tutorialsConfig;

    @InjectMocks
    private SongService songService;

    @TempDir
    Path tempDir;

    private Song buildSong(Long id, String slug, String title, String artist) {
        return Song.builder()
                .id(id)
                .slug(slug)
                .title(title)
                .artist(artist)
                .videoPath(slug + "/video.mp4")
                .srtPath(slug + "/subtitle.srt")
                .pdfPath(slug + "/tablature.pdf")
                .genre("Rock")
                .durationSeconds(240)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testGetAllSongs_returnsAllSongs() {
        Song song1 = buildSong(1L, "wonderwall", "Wonderwall", "Oasis");
        Song song2 = buildSong(2L, "hotel-california", "Hotel California", "Eagles");
        when(songRepository.findAll()).thenReturn(Arrays.asList(song1, song2));
        when(userPreferenceRepository.findBySongSlug(anyString())).thenReturn(Optional.empty());

        List<SongDto> result = songService.getAllSongs();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getSlug()).isEqualTo("wonderwall");
        assertThat(result.get(1).getSlug()).isEqualTo("hotel-california");
        verify(songRepository, times(1)).findAll();
    }

    @Test
    void testGetAllSongs_returnsEmptyList_whenNoSongs() {
        when(songRepository.findAll()).thenReturn(List.of());

        List<SongDto> result = songService.getAllSongs();

        assertThat(result).isEmpty();
        verify(songRepository, times(1)).findAll();
    }

    @Test
    void testGetSongBySlug_returnsSong_whenFound() {
        Song song = buildSong(1L, "wonderwall", "Wonderwall", "Oasis");
        when(songRepository.findBySlug("wonderwall")).thenReturn(Optional.of(song));
        when(userPreferenceRepository.findBySongSlug("wonderwall")).thenReturn(Optional.empty());

        SongDto result = songService.getSongBySlug("wonderwall");

        assertThat(result).isNotNull();
        assertThat(result.getSlug()).isEqualTo("wonderwall");
        assertThat(result.getTitle()).isEqualTo("Wonderwall");
        assertThat(result.getArtist()).isEqualTo("Oasis");
    }

    @Test
    void testGetSongBySlug_throwsException_whenNotFound() {
        when(songRepository.findBySlug("nonexistent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> songService.getSongBySlug("nonexistent"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("nonexistent");
    }

    @Test
    void testGetSongBySlug_includesPreference_whenPresent() {
        Song song = buildSong(1L, "wonderwall", "Wonderwall", "Oasis");
        UserPreference pref = new UserPreference();
        pref.setSongSlug("wonderwall");
        pref.setFavorite(true);
        pref.setLevel(3);
        when(songRepository.findBySlug("wonderwall")).thenReturn(Optional.of(song));
        when(userPreferenceRepository.findBySongSlug("wonderwall")).thenReturn(Optional.of(pref));

        SongDto result = songService.getSongBySlug("wonderwall");

        assertThat(result.getPreference()).isNotNull();
        assertThat(result.getPreference().getFavorite()).isTrue();
    }

    @Test
    void testSearchSongs_returnsMatchingSongs() {
        Song song = buildSong(1L, "wonderwall", "Wonderwall", "Oasis");
        when(songRepository.findByTitleContainingIgnoreCaseOrArtistContainingIgnoreCase("wonder", "wonder"))
                .thenReturn(List.of(song));
        when(userPreferenceRepository.findBySongSlug(anyString())).thenReturn(Optional.empty());

        List<SongDto> result = songService.searchSongs("wonder");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Wonderwall");
    }

    @Test
    void testSearchSongs_returnsEmpty_whenNoMatch() {
        when(songRepository.findByTitleContainingIgnoreCaseOrArtistContainingIgnoreCase(anyString(), anyString()))
                .thenReturn(List.of());

        List<SongDto> result = songService.searchSongs("xyz123notfound");

        assertThat(result).isEmpty();
    }

    @Test
    void testScanTutorialsDirectory_returnsZero_whenPathDoesNotExist() {
        when(tutorialsConfig.getTutorialsPath()).thenReturn("/nonexistent/path/that/does/not/exist");

        int count = songService.scanTutorialsDirectory();

        assertThat(count).isEqualTo(0);
        verify(songRepository, never()).save(any());
    }

    @Test
    void testScanTutorialsDirectory_scansVideoFiles_andUpsertsSongs() throws IOException {
        // Create a subdirectory with a video file
        Path songDir = tempDir.resolve("wonderwall");
        Files.createDirectories(songDir);
        Path videoFile = songDir.resolve("video.mp4");
        Files.write(videoFile, "fake mp4 content".getBytes());

        when(tutorialsConfig.getTutorialsPath()).thenReturn(tempDir.toString());
        when(songRepository.findBySlug(anyString())).thenReturn(Optional.empty());
        when(songRepository.save(any(Song.class))).thenAnswer(invocation -> invocation.getArgument(0));

        int count = songService.scanTutorialsDirectory();

        assertThat(count).isEqualTo(1);
        verify(songRepository, times(1)).save(any(Song.class));
    }

    @Test
    void testScanTutorialsDirectory_updatesExistingSong() throws IOException {
        Path songDir = tempDir.resolve("hotel-california");
        Files.createDirectories(songDir);
        Path videoFile = songDir.resolve("video.mp4");
        Files.write(videoFile, "fake mp4 content".getBytes());

        Song existingSong = buildSong(1L, "hotel-california", "Hotel California", "Eagles");
        when(tutorialsConfig.getTutorialsPath()).thenReturn(tempDir.toString());
        when(songRepository.findBySlug("hotel-california")).thenReturn(Optional.of(existingSong));
        when(songRepository.save(any(Song.class))).thenAnswer(invocation -> invocation.getArgument(0));

        int count = songService.scanTutorialsDirectory();

        assertThat(count).isEqualTo(1);
        verify(songRepository, times(1)).save(existingSong);
    }

    @Test
    void testScanTutorialsDirectory_detectsSrtAndPdfFiles() throws IOException {
        Path songDir = tempDir.resolve("wonderwall");
        Files.createDirectories(songDir);
        Files.write(songDir.resolve("video.mp4"), "fake mp4".getBytes());
        Files.write(songDir.resolve("subtitle.srt"), "fake srt".getBytes());
        Files.write(songDir.resolve("tablature.pdf"), "fake pdf".getBytes());

        when(tutorialsConfig.getTutorialsPath()).thenReturn(tempDir.toString());
        when(songRepository.findBySlug(anyString())).thenReturn(Optional.empty());
        when(songRepository.save(any(Song.class))).thenAnswer(invocation -> {
            Song saved = invocation.getArgument(0);
            assertThat(saved.getSrtPath()).isNotNull();
            assertThat(saved.getPdfPath()).isNotNull();
            return saved;
        });

        int count = songService.scanTutorialsDirectory();

        assertThat(count).isEqualTo(1);
    }

    @Test
    void testScanTutorialsDirectory_handlesWebmAndMkvFiles() throws IOException {
        Files.write(tempDir.resolve("song1.webm"), "fake webm".getBytes());
        Files.write(tempDir.resolve("song2.mkv"), "fake mkv".getBytes());

        when(tutorialsConfig.getTutorialsPath()).thenReturn(tempDir.toString());
        when(songRepository.findBySlug(anyString())).thenReturn(Optional.empty());
        when(songRepository.save(any(Song.class))).thenAnswer(invocation -> invocation.getArgument(0));

        int count = songService.scanTutorialsDirectory();

        assertThat(count).isEqualTo(2);
    }

    @Test
    void testScanTutorialsDirectory_ignoresNonVideoFiles() throws IOException {
        Files.write(tempDir.resolve("readme.txt"), "not a video".getBytes());
        Files.write(tempDir.resolve("image.jpg"), "not a video".getBytes());

        when(tutorialsConfig.getTutorialsPath()).thenReturn(tempDir.toString());

        int count = songService.scanTutorialsDirectory();

        assertThat(count).isEqualTo(0);
        verify(songRepository, never()).save(any());
    }

    @Test
    void testToDto_setsSrtFlag_whenSrtPathPresent() {
        Song song = buildSong(1L, "test-song", "Test Song", "Artist");
        song.setSrtPath("test-song/sub.srt");
        when(userPreferenceRepository.findBySongSlug("test-song")).thenReturn(Optional.empty());

        SongDto dto = songService.toDto(song);

        assertThat(dto.isHasSrt()).isTrue();
        assertThat(dto.isHasPdf()).isTrue();
    }

    @Test
    void testToDto_clearsSrtFlag_whenSrtPathNull() {
        Song song = buildSong(1L, "test-song", "Test Song", "Artist");
        song.setSrtPath(null);
        song.setPdfPath(null);
        when(userPreferenceRepository.findBySongSlug("test-song")).thenReturn(Optional.empty());

        SongDto dto = songService.toDto(song);

        assertThat(dto.isHasSrt()).isFalse();
        assertThat(dto.isHasPdf()).isFalse();
    }

    @Test
    void testScanTutorialsDirectory_updatesExistingSong_withBlankTitle() throws IOException {
        Path songDir = tempDir.resolve("new-song");
        Files.createDirectories(songDir);
        Files.write(songDir.resolve("video.mp4"), "fake mp4".getBytes());

        Song existingSong = Song.builder()
                .id(1L)
                .slug("new-song")
                .title("")
                .build();

        when(tutorialsConfig.getTutorialsPath()).thenReturn(tempDir.toString());
        when(songRepository.findBySlug("new-song")).thenReturn(Optional.of(existingSong));
        when(songRepository.save(any(Song.class))).thenAnswer(invocation -> invocation.getArgument(0));

        int count = songService.scanTutorialsDirectory();

        assertThat(count).isEqualTo(1);
        assertThat(existingSong.getTitle()).isEqualTo("New Song");
    }
}
