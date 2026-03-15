package com.pdelebarre.guitartutorial.repository;

import com.pdelebarre.guitartutorial.entity.UserPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserPreferenceRepository extends JpaRepository<UserPreference, Long> {

    Optional<UserPreference> findBySongSlug(String songSlug);
}
