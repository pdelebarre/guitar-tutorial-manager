package com.pdelebarre.guitartutorial.service;

import com.pdelebarre.guitartutorial.entity.UserPreference;
import com.pdelebarre.guitartutorial.repository.UserPreferenceRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreferenceServiceTest {

    @Mock
    private UserPreferenceRepository userPreferenceRepository;

    @InjectMocks
    private UserPreferenceService userPreferenceService;

    private UserPreference buildPreference(Long id, String songSlug, Integer level, Boolean favorite, String notes) {
        UserPreference pref = new UserPreference();
        pref.setId(id);
        pref.setSongSlug(songSlug);
        pref.setLevel(level);
        pref.setFavorite(favorite);
        pref.setCustomTitle("Custom: " + songSlug);
        pref.setLastWatched(LocalDateTime.now());
        pref.setWatchCount(5);
        pref.setNotes(notes);
        return pref;
    }

    @Test
    void testGetAllPreferences_returnsAllPreferences() {
        UserPreference pref1 = buildPreference(1L, "wonderwall", 3, true, "Great song");
        UserPreference pref2 = buildPreference(2L, "hotel-california", 2, false, "Hard chords");
        when(userPreferenceRepository.findAll()).thenReturn(Arrays.asList(pref1, pref2));

        List<UserPreference> result = userPreferenceService.getAllPreferences();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getSongSlug()).isEqualTo("wonderwall");
        assertThat(result.get(1).getSongSlug()).isEqualTo("hotel-california");
        verify(userPreferenceRepository, times(1)).findAll();
    }

    @Test
    void testGetAllPreferences_returnsEmptyList_whenNoPreferences() {
        when(userPreferenceRepository.findAll()).thenReturn(List.of());

        List<UserPreference> result = userPreferenceService.getAllPreferences();

        assertThat(result).isEmpty();
    }

    @Test
    void testGetPreference_returnsExistingPreference_whenFound() {
        UserPreference pref = buildPreference(1L, "wonderwall", 3, true, "Great song");
        when(userPreferenceRepository.findBySongSlug("wonderwall")).thenReturn(Optional.of(pref));

        UserPreference result = userPreferenceService.getPreference("wonderwall");

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getSongSlug()).isEqualTo("wonderwall");
        assertThat(result.getLevel()).isEqualTo(3);
        assertThat(result.getFavorite()).isTrue();
    }

    @Test
    void testGetPreference_returnsDefaultPreference_whenNotFound() {
        when(userPreferenceRepository.findBySongSlug("new-song")).thenReturn(Optional.empty());

        UserPreference result = userPreferenceService.getPreference("new-song");

        assertThat(result).isNotNull();
        assertThat(result.getSongSlug()).isEqualTo("new-song");
        assertThat(result.getId()).isNull();
        assertThat(result.getLevel()).isNull();
        assertThat(result.getFavorite()).isNull();
    }

    @Test
    void testUpsertPreference_insertsNewPreference_whenNotExists() {
        UserPreference input = buildPreference(null, null, 2, true, "Good song");
        UserPreference saved = buildPreference(1L, "wonderwall", 2, true, "Good song");

        when(userPreferenceRepository.findBySongSlug("wonderwall")).thenReturn(Optional.empty());
        when(userPreferenceRepository.save(any(UserPreference.class))).thenReturn(saved);

        UserPreference result = userPreferenceService.upsertPreference("wonderwall", input);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(userPreferenceRepository, times(1)).save(any(UserPreference.class));
    }

    @Test
    void testUpsertPreference_updatesExistingPreference_whenExists() {
        UserPreference existing = buildPreference(1L, "wonderwall", 1, false, "Old notes");
        UserPreference update = buildPreference(null, null, 5, true, "New notes");

        when(userPreferenceRepository.findBySongSlug("wonderwall")).thenReturn(Optional.of(existing));
        when(userPreferenceRepository.save(existing)).thenReturn(existing);

        UserPreference result = userPreferenceService.upsertPreference("wonderwall", update);

        assertThat(existing.getLevel()).isEqualTo(5);
        assertThat(existing.getFavorite()).isTrue();
        assertThat(existing.getNotes()).isEqualTo("New notes");
        assertThat(existing.getSongSlug()).isEqualTo("wonderwall");
        verify(userPreferenceRepository, times(1)).save(existing);
    }

    @Test
    void testUpsertPreference_setsSongSlug_whenInsertingNew() {
        UserPreference input = buildPreference(null, null, 3, false, "Notes");

        when(userPreferenceRepository.findBySongSlug("new-song")).thenReturn(Optional.empty());
        when(userPreferenceRepository.save(any(UserPreference.class))).thenAnswer(invocation -> {
            UserPreference pref = invocation.getArgument(0);
            assertThat(pref.getSongSlug()).isEqualTo("new-song");
            return pref;
        });

        userPreferenceService.upsertPreference("new-song", input);

        verify(userPreferenceRepository, times(1)).save(any(UserPreference.class));
    }

    @Test
    void testUpsertPreference_updatesAllFields() {
        UserPreference existing = buildPreference(1L, "wonderwall", 1, false, "Old");
        UserPreference update = new UserPreference();
        update.setLevel(4);
        update.setFavorite(true);
        update.setCustomTitle("My Custom Title");
        LocalDateTime now = LocalDateTime.now();
        update.setLastWatched(now);
        update.setWatchCount(10);
        update.setNotes("Updated notes");

        when(userPreferenceRepository.findBySongSlug("wonderwall")).thenReturn(Optional.of(existing));
        when(userPreferenceRepository.save(existing)).thenReturn(existing);

        userPreferenceService.upsertPreference("wonderwall", update);

        assertThat(existing.getLevel()).isEqualTo(4);
        assertThat(existing.getFavorite()).isTrue();
        assertThat(existing.getCustomTitle()).isEqualTo("My Custom Title");
        assertThat(existing.getLastWatched()).isEqualTo(now);
        assertThat(existing.getWatchCount()).isEqualTo(10);
        assertThat(existing.getNotes()).isEqualTo("Updated notes");
    }
}
