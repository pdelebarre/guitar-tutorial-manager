package com.pdelebarre.guitartutorial.controller;

import com.pdelebarre.guitartutorial.dto.ApiResponse;
import com.pdelebarre.guitartutorial.dto.PlaylistDto;
import com.pdelebarre.guitartutorial.entity.Playlist;
import com.pdelebarre.guitartutorial.entity.PlaylistItem;
import com.pdelebarre.guitartutorial.service.PlaylistService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
public class PlaylistController {

    private final PlaylistService playlistService;

    @GetMapping("/")
    public ResponseEntity<ApiResponse<List<PlaylistDto>>> getAllPlaylists() {
        log.debug("GET /api/playlists/");
        List<PlaylistDto> playlists = playlistService.getAllPlaylists();
        return ResponseEntity.ok(ApiResponse.success(playlists));
    }

    @PostMapping("/")
    public ResponseEntity<ApiResponse<Playlist>> createPlaylist(@RequestBody Playlist playlist) {
        log.debug("POST /api/playlists/");
        Playlist created = playlistService.createPlaylist(playlist);
        return ResponseEntity.ok(ApiResponse.success(created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PlaylistDto>> getPlaylistById(@PathVariable Long id) {
        log.debug("GET /api/playlists/{}", id);
        PlaylistDto playlist = playlistService.getPlaylistById(id);
        return ResponseEntity.ok(ApiResponse.success(playlist));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Playlist>> updatePlaylist(
            @PathVariable Long id,
            @RequestBody Playlist playlist) {
        log.debug("PUT /api/playlists/{}", id);
        Playlist updated = playlistService.updatePlaylist(id, playlist);
        return ResponseEntity.ok(ApiResponse.success(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePlaylist(@PathVariable Long id) {
        log.debug("DELETE /api/playlists/{}", id);
        playlistService.deletePlaylist(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/{id}/items")
    public ResponseEntity<ApiResponse<PlaylistItem>> addItem(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        log.debug("POST /api/playlists/{}/items", id);
        String songSlug = body.get("songSlug");
        PlaylistItem item = playlistService.addItemToPlaylist(id, songSlug);
        return ResponseEntity.ok(ApiResponse.success(item));
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public ResponseEntity<ApiResponse<Void>> removeItem(
            @PathVariable Long id,
            @PathVariable Long itemId) {
        log.debug("DELETE /api/playlists/{}/items/{}", id, itemId);
        playlistService.removeItemFromPlaylist(id, itemId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PutMapping("/{id}/items/reorder")
    public ResponseEntity<ApiResponse<Void>> reorderItems(
            @PathVariable Long id,
            @RequestBody List<Long> itemIds) {
        log.debug("PUT /api/playlists/{}/items/reorder", id);
        playlistService.reorderItems(id, itemIds);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
