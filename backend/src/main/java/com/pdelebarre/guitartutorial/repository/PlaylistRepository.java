package com.pdelebarre.guitartutorial.repository;

import com.pdelebarre.guitartutorial.entity.Playlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlaylistRepository extends JpaRepository<Playlist, Long> {
}
