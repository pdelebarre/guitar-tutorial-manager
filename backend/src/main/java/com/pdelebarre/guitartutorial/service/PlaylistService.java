package com.pdelebarre.guitartutorial.service;

import com.pdelebarre.guitartutorial.dto.PlaylistDto;
import com.pdelebarre.guitartutorial.dto.PlaylistItemDto;
import com.pdelebarre.guitartutorial.entity.Playlist;
import com.pdelebarre.guitartutorial.entity.PlaylistItem;
import com.pdelebarre.guitartutorial.entity.Song;
import com.pdelebarre.guitartutorial.exception.ResourceNotFoundException;
import com.pdelebarre.guitartutorial.repository.PlaylistItemRepository;
import com.pdelebarre.guitartutorial.repository.PlaylistRepository;
import com.pdelebarre.guitartutorial.repository.SongRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlaylistService {

    private final PlaylistRepository playlistRepository;
    private final PlaylistItemRepository playlistItemRepository;
    private final SongRepository songRepository;

    public List<PlaylistDto> getAllPlaylists() {
        log.debug("Fetching all playlists");
        return playlistRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public PlaylistDto getPlaylistById(Long id) {
        log.debug("Fetching playlist with id: {}", id);
        Playlist playlist = playlistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist not found with id: " + id));
        return toDto(playlist);
    }

    public Playlist createPlaylist(Playlist playlist) {
        log.debug("Creating playlist: {}", playlist.getName());
        return playlistRepository.save(playlist);
    }

    public Playlist updatePlaylist(Long id, Playlist playlist) {
        log.debug("Updating playlist with id: {}", id);
        Playlist existing = playlistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist not found with id: " + id));
        existing.setName(playlist.getName());
        existing.setDescription(playlist.getDescription());
        return playlistRepository.save(existing);
    }

    public void deletePlaylist(Long id) {
        log.debug("Deleting playlist with id: {}", id);
        playlistRepository.deleteById(id);
    }

    public PlaylistItem addItemToPlaylist(Long playlistId, String songSlug) {
        log.debug("Adding song {} to playlist {}", songSlug, playlistId);
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist not found with id: " + playlistId));

        List<PlaylistItem> existingItems = playlistItemRepository.findByPlaylistIdOrderByPositionAsc(playlistId);
        int nextPosition = existingItems.isEmpty() ? 0 : existingItems.get(existingItems.size() - 1).getPosition() + 1;

        PlaylistItem item = PlaylistItem.builder()
                .playlist(playlist)
                .songSlug(songSlug)
                .position(nextPosition)
                .build();

        return playlistItemRepository.save(item);
    }

    public void removeItemFromPlaylist(Long playlistId, Long itemId) {
        log.debug("Removing item {} from playlist {}", itemId, playlistId);
        playlistItemRepository.deleteByPlaylistIdAndId(playlistId, itemId);
    }

    public void reorderItems(Long playlistId, List<Long> itemIds) {
        log.debug("Reordering items in playlist {}", playlistId);
        List<PlaylistItem> items = playlistItemRepository.findByPlaylistIdOrderByPositionAsc(playlistId);

        for (int i = 0; i < itemIds.size(); i++) {
            final Long itemId = itemIds.get(i);
            final int position = i;
            items.stream()
                    .filter(item -> item.getId().equals(itemId))
                    .findFirst()
                    .ifPresent(item -> item.setPosition(position));
        }

        playlistItemRepository.saveAll(items);
    }

    private PlaylistDto toDto(Playlist playlist) {
        List<PlaylistItem> items = playlistItemRepository.findByPlaylistIdOrderByPositionAsc(playlist.getId());

        List<PlaylistItemDto> itemDtos = items.stream()
                .map(item -> {
                    String songTitle = songRepository.findBySlug(item.getSongSlug())
                            .map(Song::getTitle)
                            .orElse(item.getSongSlug());
                    return PlaylistItemDto.builder()
                            .id(item.getId())
                            .songSlug(item.getSongSlug())
                            .songTitle(songTitle)
                            .position(item.getPosition())
                            .build();
                })
                .collect(Collectors.toList());

        return PlaylistDto.builder()
                .id(playlist.getId())
                .name(playlist.getName())
                .description(playlist.getDescription())
                .items(itemDtos)
                .createdAt(playlist.getCreatedAt())
                .build();
    }
}
