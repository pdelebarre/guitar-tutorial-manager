package com.pdelebarre.guitartutorial.service;

import com.pdelebarre.guitartutorial.dto.PlaylistDto;
import com.pdelebarre.guitartutorial.entity.Playlist;
import com.pdelebarre.guitartutorial.entity.PlaylistItem;
import com.pdelebarre.guitartutorial.entity.Song;
import com.pdelebarre.guitartutorial.exception.ResourceNotFoundException;
import com.pdelebarre.guitartutorial.repository.PlaylistItemRepository;
import com.pdelebarre.guitartutorial.repository.PlaylistRepository;
import com.pdelebarre.guitartutorial.repository.SongRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlaylistServiceTest {

    @Mock
    private PlaylistRepository playlistRepository;

    @Mock
    private PlaylistItemRepository playlistItemRepository;

    @Mock
    private SongRepository songRepository;

    @InjectMocks
    private PlaylistService playlistService;

    private Playlist buildPlaylist(Long id, String name, String description) {
        return Playlist.builder()
                .id(id)
                .name(name)
                .description(description)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    private PlaylistItem buildPlaylistItem(Long id, Playlist playlist, String songSlug, int position) {
        return PlaylistItem.builder()
                .id(id)
                .playlist(playlist)
                .songSlug(songSlug)
                .position(position)
                .build();
    }

    @Test
    void testGetAllPlaylists_returnsAllPlaylists() {
        Playlist p1 = buildPlaylist(1L, "My Favorites", "Favorite songs");
        Playlist p2 = buildPlaylist(2L, "Practice List", "Songs to practice");
        when(playlistRepository.findAll()).thenReturn(Arrays.asList(p1, p2));
        when(playlistItemRepository.findByPlaylistIdOrderByPositionAsc(anyLong())).thenReturn(List.of());

        List<PlaylistDto> result = playlistService.getAllPlaylists();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("My Favorites");
        assertThat(result.get(1).getName()).isEqualTo("Practice List");
    }

    @Test
    void testGetAllPlaylists_returnsEmptyList_whenNoPlaylists() {
        when(playlistRepository.findAll()).thenReturn(List.of());

        List<PlaylistDto> result = playlistService.getAllPlaylists();

        assertThat(result).isEmpty();
    }

    @Test
    void testGetPlaylistById_returnsPlaylist_whenFound() {
        Playlist playlist = buildPlaylist(1L, "My Favorites", "Favorite songs");
        when(playlistRepository.findById(1L)).thenReturn(Optional.of(playlist));
        when(playlistItemRepository.findByPlaylistIdOrderByPositionAsc(1L)).thenReturn(List.of());

        PlaylistDto result = playlistService.getPlaylistById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("My Favorites");
    }

    @Test
    void testGetPlaylistById_throwsException_whenNotFound() {
        when(playlistRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> playlistService.getPlaylistById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void testGetPlaylistById_includesItems_whenItemsPresent() {
        Playlist playlist = buildPlaylist(1L, "My List", "desc");
        PlaylistItem item1 = buildPlaylistItem(1L, playlist, "wonderwall", 0);
        PlaylistItem item2 = buildPlaylistItem(2L, playlist, "hotel-california", 1);
        Song song1 = Song.builder().slug("wonderwall").title("Wonderwall").build();
        Song song2 = Song.builder().slug("hotel-california").title("Hotel California").build();

        when(playlistRepository.findById(1L)).thenReturn(Optional.of(playlist));
        when(playlistItemRepository.findByPlaylistIdOrderByPositionAsc(1L))
                .thenReturn(Arrays.asList(item1, item2));
        when(songRepository.findBySlug("wonderwall")).thenReturn(Optional.of(song1));
        when(songRepository.findBySlug("hotel-california")).thenReturn(Optional.of(song2));

        PlaylistDto result = playlistService.getPlaylistById(1L);

        assertThat(result.getItems()).hasSize(2);
        assertThat(result.getItems().get(0).getSongSlug()).isEqualTo("wonderwall");
        assertThat(result.getItems().get(0).getSongTitle()).isEqualTo("Wonderwall");
        assertThat(result.getItems().get(1).getSongSlug()).isEqualTo("hotel-california");
    }

    @Test
    void testGetPlaylistById_usesSongSlugAsTitle_whenSongNotFound() {
        Playlist playlist = buildPlaylist(1L, "My List", "desc");
        PlaylistItem item = buildPlaylistItem(1L, playlist, "unknown-slug", 0);

        when(playlistRepository.findById(1L)).thenReturn(Optional.of(playlist));
        when(playlistItemRepository.findByPlaylistIdOrderByPositionAsc(1L)).thenReturn(List.of(item));
        when(songRepository.findBySlug("unknown-slug")).thenReturn(Optional.empty());

        PlaylistDto result = playlistService.getPlaylistById(1L);

        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getItems().get(0).getSongTitle()).isEqualTo("unknown-slug");
    }

    @Test
    void testCreatePlaylist_savesAndReturnsPlaylist() {
        Playlist playlist = buildPlaylist(null, "New Playlist", "desc");
        Playlist saved = buildPlaylist(1L, "New Playlist", "desc");
        when(playlistRepository.save(playlist)).thenReturn(saved);

        Playlist result = playlistService.createPlaylist(playlist);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("New Playlist");
        verify(playlistRepository, times(1)).save(playlist);
    }

    @Test
    void testUpdatePlaylist_updatesNameAndDescription() {
        Playlist existing = buildPlaylist(1L, "Old Name", "Old Desc");
        Playlist update = buildPlaylist(null, "New Name", "New Desc");
        when(playlistRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(playlistRepository.save(existing)).thenReturn(existing);

        Playlist result = playlistService.updatePlaylist(1L, update);

        assertThat(existing.getName()).isEqualTo("New Name");
        assertThat(existing.getDescription()).isEqualTo("New Desc");
        verify(playlistRepository, times(1)).save(existing);
    }

    @Test
    void testUpdatePlaylist_throwsException_whenNotFound() {
        Playlist update = buildPlaylist(null, "New Name", "New Desc");
        when(playlistRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> playlistService.updatePlaylist(999L, update))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void testDeletePlaylist_deletesById() {
        doNothing().when(playlistRepository).deleteById(1L);

        playlistService.deletePlaylist(1L);

        verify(playlistRepository, times(1)).deleteById(1L);
    }

    @Test
    void testAddItemToPlaylist_addsItemAtNextPosition() {
        Playlist playlist = buildPlaylist(1L, "My Playlist", "desc");
        PlaylistItem existingItem = buildPlaylistItem(1L, playlist, "song1", 0);
        PlaylistItem savedItem = buildPlaylistItem(2L, playlist, "wonderwall", 1);

        when(playlistRepository.findById(1L)).thenReturn(Optional.of(playlist));
        when(playlistItemRepository.findByPlaylistIdOrderByPositionAsc(1L))
                .thenReturn(List.of(existingItem));
        when(playlistItemRepository.save(any(PlaylistItem.class))).thenReturn(savedItem);

        PlaylistItem result = playlistService.addItemToPlaylist(1L, "wonderwall");

        assertThat(result).isNotNull();
        assertThat(result.getSongSlug()).isEqualTo("wonderwall");
        verify(playlistItemRepository, times(1)).save(any(PlaylistItem.class));
    }

    @Test
    void testAddItemToPlaylist_addsAtPositionZero_whenEmpty() {
        Playlist playlist = buildPlaylist(1L, "My Playlist", "desc");
        PlaylistItem savedItem = buildPlaylistItem(1L, playlist, "wonderwall", 0);

        when(playlistRepository.findById(1L)).thenReturn(Optional.of(playlist));
        when(playlistItemRepository.findByPlaylistIdOrderByPositionAsc(1L))
                .thenReturn(List.of());
        when(playlistItemRepository.save(any(PlaylistItem.class))).thenReturn(savedItem);

        PlaylistItem result = playlistService.addItemToPlaylist(1L, "wonderwall");

        assertThat(result).isNotNull();
    }

    @Test
    void testAddItemToPlaylist_throwsException_whenPlaylistNotFound() {
        when(playlistRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> playlistService.addItemToPlaylist(999L, "wonderwall"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void testRemoveItemFromPlaylist_deletesItem() {
        doNothing().when(playlistItemRepository).deleteByPlaylistIdAndId(1L, 2L);

        playlistService.removeItemFromPlaylist(1L, 2L);

        verify(playlistItemRepository, times(1)).deleteByPlaylistIdAndId(1L, 2L);
    }

    @Test
    void testReorderItems_updatesPositions() {
        Playlist playlist = buildPlaylist(1L, "My Playlist", "desc");
        PlaylistItem item1 = buildPlaylistItem(1L, playlist, "song1", 0);
        PlaylistItem item2 = buildPlaylistItem(2L, playlist, "song2", 1);
        PlaylistItem item3 = buildPlaylistItem(3L, playlist, "song3", 2);

        when(playlistItemRepository.findByPlaylistIdOrderByPositionAsc(1L))
                .thenReturn(Arrays.asList(item1, item2, item3));
        when(playlistItemRepository.saveAll(any())).thenReturn(List.of());

        // Reverse the order
        playlistService.reorderItems(1L, Arrays.asList(3L, 2L, 1L));

        assertThat(item3.getPosition()).isEqualTo(0);
        assertThat(item2.getPosition()).isEqualTo(1);
        assertThat(item1.getPosition()).isEqualTo(2);
        verify(playlistItemRepository, times(1)).saveAll(any());
    }

    @Test
    void testReorderItems_handlesEmptyList() {
        when(playlistItemRepository.findByPlaylistIdOrderByPositionAsc(1L))
                .thenReturn(List.of());
        when(playlistItemRepository.saveAll(any())).thenReturn(List.of());

        playlistService.reorderItems(1L, List.of());

        verify(playlistItemRepository, times(1)).saveAll(any());
    }
}
