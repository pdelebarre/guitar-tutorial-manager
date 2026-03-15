package com.pdelebarre.guitartutorial.repository;

import com.pdelebarre.guitartutorial.entity.PlaylistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface PlaylistItemRepository extends JpaRepository<PlaylistItem, Long> {

    List<PlaylistItem> findByPlaylistIdOrderByPositionAsc(Long playlistId);

    @Transactional
    void deleteByPlaylistIdAndId(Long playlistId, Long itemId);
}
