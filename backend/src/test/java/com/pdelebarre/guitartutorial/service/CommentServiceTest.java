package com.pdelebarre.guitartutorial.service;

import com.pdelebarre.guitartutorial.entity.Comment;
import com.pdelebarre.guitartutorial.exception.ResourceNotFoundException;
import com.pdelebarre.guitartutorial.repository.CommentRepository;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @InjectMocks
    private CommentService commentService;

    private Comment buildComment(Long id, String songSlug, String content, Integer timestampSeconds) {
        return Comment.builder()
                .id(id)
                .songSlug(songSlug)
                .content(content)
                .timestampSeconds(timestampSeconds)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testGetCommentsBySong_returnsCommentsForSong() {
        Comment comment1 = buildComment(1L, "wonderwall", "Great tutorial!", 30);
        Comment comment2 = buildComment(2L, "wonderwall", "Very helpful", 60);
        when(commentRepository.findBySongSlugOrderByCreatedAtDesc("wonderwall"))
                .thenReturn(Arrays.asList(comment1, comment2));

        List<Comment> result = commentService.getCommentsBySong("wonderwall");

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getSongSlug()).isEqualTo("wonderwall");
        assertThat(result.get(0).getContent()).isEqualTo("Great tutorial!");
        verify(commentRepository, times(1)).findBySongSlugOrderByCreatedAtDesc("wonderwall");
    }

    @Test
    void testGetCommentsBySong_returnsEmptyList_whenNoComments() {
        when(commentRepository.findBySongSlugOrderByCreatedAtDesc("nonexistent"))
                .thenReturn(List.of());

        List<Comment> result = commentService.getCommentsBySong("nonexistent");

        assertThat(result).isEmpty();
    }

    @Test
    void testAddComment_savesCommentWithSongSlug() {
        Comment comment = buildComment(null, null, "Great tutorial!", 30);
        Comment savedComment = buildComment(1L, "wonderwall", "Great tutorial!", 30);
        when(commentRepository.save(any(Comment.class))).thenReturn(savedComment);

        Comment result = commentService.addComment("wonderwall", comment);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(comment.getSongSlug()).isEqualTo("wonderwall");
        verify(commentRepository, times(1)).save(comment);
    }

    @Test
    void testAddComment_overridesSongSlug() {
        Comment comment = buildComment(null, "wrong-slug", "Some comment", null);
        Comment savedComment = buildComment(1L, "correct-slug", "Some comment", null);
        when(commentRepository.save(any(Comment.class))).thenReturn(savedComment);

        commentService.addComment("correct-slug", comment);

        assertThat(comment.getSongSlug()).isEqualTo("correct-slug");
    }

    @Test
    void testUpdateComment_updatesExistingComment() {
        Comment existing = buildComment(1L, "wonderwall", "Old content", 10);
        Comment update = buildComment(null, null, "Updated content", 20);
        Comment saved = buildComment(1L, "wonderwall", "Updated content", 20);

        when(commentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(commentRepository.save(existing)).thenReturn(saved);

        Comment result = commentService.updateComment(1L, update);

        assertThat(result.getContent()).isEqualTo("Updated content");
        assertThat(result.getTimestampSeconds()).isEqualTo(20);
        verify(commentRepository, times(1)).save(existing);
    }

    @Test
    void testUpdateComment_throwsException_whenNotFound() {
        Comment update = buildComment(null, null, "Updated content", 20);
        when(commentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commentService.updateComment(999L, update))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void testUpdateComment_updatesContentAndTimestamp() {
        Comment existing = buildComment(1L, "hotel-california", "Old text", 100);
        Comment updateData = buildComment(null, null, "New text", 200);

        when(commentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(commentRepository.save(any(Comment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Comment result = commentService.updateComment(1L, updateData);

        assertThat(existing.getContent()).isEqualTo("New text");
        assertThat(existing.getTimestampSeconds()).isEqualTo(200);
    }

    @Test
    void testDeleteComment_deletesById() {
        doNothing().when(commentRepository).deleteById(1L);

        commentService.deleteComment(1L);

        verify(commentRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteComment_callsRepositoryWithCorrectId() {
        doNothing().when(commentRepository).deleteById(42L);

        commentService.deleteComment(42L);

        verify(commentRepository).deleteById(eq(42L));
    }
}
