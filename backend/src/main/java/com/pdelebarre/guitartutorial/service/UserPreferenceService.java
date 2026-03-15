package com.pdelebarre.guitartutorial.service;

import com.pdelebarre.guitartutorial.entity.UserPreference;
import com.pdelebarre.guitartutorial.repository.UserPreferenceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserPreferenceService {

    private final UserPreferenceRepository userPreferenceRepository;

    public List<UserPreference> getAllPreferences() {
        log.debug("Fetching all user preferences");
        return userPreferenceRepository.findAll();
    }

    public UserPreference getPreference(String songSlug) {
        log.debug("Fetching preference for song: {}", songSlug);
        return userPreferenceRepository.findBySongSlug(songSlug)
                .orElseGet(() -> {
                    UserPreference empty = new UserPreference();
                    empty.setSongSlug(songSlug);
                    return empty;
                });
    }

    public UserPreference upsertPreference(String songSlug, UserPreference preference) {
        log.debug("Upserting preference for song: {}", songSlug);
        Optional<UserPreference> existingOpt = userPreferenceRepository.findBySongSlug(songSlug);
        UserPreference entity = existingOpt.orElseGet(UserPreference::new);
        entity.setSongSlug(songSlug);
        entity.setLevel(preference.getLevel());
        entity.setFavorite(preference.getFavorite());
        entity.setCustomTitle(preference.getCustomTitle());
        entity.setLastWatched(preference.getLastWatched());
        entity.setWatchCount(preference.getWatchCount());
        entity.setNotes(preference.getNotes());
        return userPreferenceRepository.save(entity);
    }
}
