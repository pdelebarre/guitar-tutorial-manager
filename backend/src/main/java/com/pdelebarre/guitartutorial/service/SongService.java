package com.pdelebarre.guitartutorial.service;

import com.pdelebarre.guitartutorial.config.TutorialsConfig;
import com.pdelebarre.guitartutorial.dto.SongDto;
import com.pdelebarre.guitartutorial.entity.Song;
import com.pdelebarre.guitartutorial.entity.UserPreference;
import com.pdelebarre.guitartutorial.exception.ResourceNotFoundException;
import com.pdelebarre.guitartutorial.repository.SongRepository;
import com.pdelebarre.guitartutorial.repository.UserPreferenceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class SongService {

    private static final Set<String> VIDEO_EXTENSIONS = Set.of(".mp4", ".webm", ".mkv");
    private static final long CHUNK_SIZE = 1024 * 1024L;

    private final SongRepository songRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    private final TutorialsConfig tutorialsConfig;

    public List<SongDto> getAllSongs() {
        return songRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public SongDto getSongBySlug(String slug) {
        Song song = songRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Song not found with slug: " + slug));
        return toDto(song);
    }

    public List<SongDto> searchSongs(String query) {
        return songRepository.findByTitleContainingIgnoreCaseOrArtistContainingIgnoreCase(query, query)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public int scanTutorialsDirectory() {
        Path basePath = Paths.get(tutorialsConfig.getTutorialsPath());
        if (!Files.exists(basePath) || !Files.isDirectory(basePath)) {
            log.warn("Tutorials path does not exist or is not a directory: {}", basePath);
            return 0;
        }

        int count = 0;
        try (Stream<Path> walker = Files.walk(basePath)) {
            List<Path> videoPaths = walker
                    .filter(Files::isRegularFile)
                    .filter(p -> {
                        String name = p.getFileName().toString().toLowerCase();
                        return VIDEO_EXTENSIONS.stream().anyMatch(name::endsWith);
                    })
                    .collect(Collectors.toList());

            for (Path videoPath : videoPaths) {
                try {
                    count += upsertSongFromVideo(basePath, videoPath) ? 1 : 0;
                } catch (Exception e) {
                    log.error("Error processing video file: {}", videoPath, e);
                }
            }
        } catch (IOException e) {
            log.error("Error scanning tutorials directory: {}", basePath, e);
        }

        log.info("Scan complete. Found {} songs in {}", count, basePath);
        return count;
    }

    private boolean upsertSongFromVideo(Path basePath, Path videoFilePath) {
        Path parentDir = videoFilePath.getParent();
        String rawName = parentDir != null && !parentDir.equals(basePath)
                ? parentDir.getFileName().toString()
                : stripExtension(videoFilePath.getFileName().toString());

        String slug = slugify(rawName);
        String title = titleFromSlug(slug);

        // Determine relative paths from basePath
        String relativeVideoPath = basePath.relativize(videoFilePath).toString();

        // Look for matching .srt file
        String srtRelativePath = null;
        Path srtFile = findSiblingFile(videoFilePath.getParent(), slug, ".srt");
        if (srtFile != null && Files.exists(srtFile)) {
            srtRelativePath = basePath.relativize(srtFile).toString();
        }

        // Look for matching .pdf file
        String pdfRelativePath = null;
        Path pdfFile = findSiblingFile(videoFilePath.getParent(), slug, ".pdf");
        if (pdfFile != null && Files.exists(pdfFile)) {
            pdfRelativePath = basePath.relativize(pdfFile).toString();
        }

        Optional<Song> existingOpt = songRepository.findBySlug(slug);
        Song song;
        if (existingOpt.isPresent()) {
            song = existingOpt.get();
            song.setVideoPath(relativeVideoPath);
            song.setSrtPath(srtRelativePath);
            song.setPdfPath(pdfRelativePath);
            if (song.getTitle() == null || song.getTitle().isBlank()) {
                song.setTitle(title);
            }
        } else {
            song = Song.builder()
                    .slug(slug)
                    .title(title)
                    .videoPath(relativeVideoPath)
                    .srtPath(srtRelativePath)
                    .pdfPath(pdfRelativePath)
                    .build();
        }

        songRepository.save(song);
        log.debug("Upserted song: slug={}, video={}", slug, relativeVideoPath);
        return true;
    }

    private Path findSiblingFile(Path directory, String slug, String extension) {
        if (directory == null) return null;
        try (Stream<Path> dirStream = Files.list(directory)) {
            return dirStream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().toLowerCase().endsWith(extension))
                    .findFirst()
                    .orElse(null);
        } catch (IOException e) {
            log.warn("Could not list directory: {}", directory, e);
            return null;
        }
    }

    private String stripExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        return dotIndex > 0 ? filename.substring(0, dotIndex) : filename;
    }

    public SongDto toDto(Song song) {
        Optional<UserPreference> preference = userPreferenceRepository.findBySongSlug(song.getSlug());
        return SongDto.builder()
                .id(song.getId())
                .slug(song.getSlug())
                .title(song.getTitle())
                .artist(song.getArtist())
                .videoPath(song.getVideoPath())
                .hasSrt(song.getSrtPath() != null && !song.getSrtPath().isBlank())
                .hasPdf(song.getPdfPath() != null && !song.getPdfPath().isBlank())
                .genre(song.getGenre())
                .durationSeconds(song.getDurationSeconds())
                .preference(preference.orElse(null))
                .createdAt(song.getCreatedAt())
                .build();
    }

    private String slugify(String name) {
        if (name == null) return "";
        return name.toLowerCase()
                .replaceAll("[ _]+", "-")
                .replaceAll("[^a-z0-9-]", "")
                .replaceAll("-{2,}", "-")
                .replaceAll("^-|-$", "");
    }

    private String titleFromSlug(String slug) {
        if (slug == null || slug.isBlank()) return "";
        return Arrays.stream(slug.split("-"))
                .map(word -> word.isBlank() ? word
                        : Character.toUpperCase(word.charAt(0)) + word.substring(1))
                .collect(Collectors.joining(" "));
    }
}
