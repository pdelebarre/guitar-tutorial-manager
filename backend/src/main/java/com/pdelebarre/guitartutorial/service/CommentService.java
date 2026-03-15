package com.pdelebarre.guitartutorial.service;

import com.pdelebarre.guitartutorial.entity.Comment;
import com.pdelebarre.guitartutorial.exception.ResourceNotFoundException;
import com.pdelebarre.guitartutorial.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;

    public List<Comment> getCommentsBySong(String songSlug) {
        log.debug("Fetching comments for song: {}", songSlug);
        return commentRepository.findBySongSlugOrderByCreatedAtDesc(songSlug);
    }

    public Comment addComment(String songSlug, Comment comment) {
        log.debug("Adding comment to song: {}", songSlug);
        comment.setSongSlug(songSlug);
        return commentRepository.save(comment);
    }

    public Comment updateComment(Long id, Comment comment) {
        log.debug("Updating comment with id: {}", id);
        Comment existing = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + id));
        existing.setContent(comment.getContent());
        existing.setTimestampSeconds(comment.getTimestampSeconds());
        return commentRepository.save(existing);
    }

    public void deleteComment(Long id) {
        log.debug("Deleting comment with id: {}", id);
        commentRepository.deleteById(id);
    }
}
