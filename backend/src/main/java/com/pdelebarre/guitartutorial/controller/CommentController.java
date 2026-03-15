package com.pdelebarre.guitartutorial.controller;

import com.pdelebarre.guitartutorial.dto.ApiResponse;
import com.pdelebarre.guitartutorial.entity.Comment;
import com.pdelebarre.guitartutorial.service.CommentService;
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

@Slf4j
@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<List<Comment>>> getComments(@PathVariable String slug) {
        log.debug("GET /api/comments/{}", slug);
        List<Comment> comments = commentService.getCommentsBySong(slug);
        return ResponseEntity.ok(ApiResponse.success(comments));
    }

    @PostMapping("/{slug}")
    public ResponseEntity<ApiResponse<Comment>> addComment(
            @PathVariable String slug,
            @RequestBody Comment comment) {
        log.debug("POST /api/comments/{}", slug);
        Comment saved = commentService.addComment(slug, comment);
        return ResponseEntity.ok(ApiResponse.success(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Comment>> updateComment(
            @PathVariable Long id,
            @RequestBody Comment comment) {
        log.debug("PUT /api/comments/{}", id);
        Comment updated = commentService.updateComment(id, comment);
        return ResponseEntity.ok(ApiResponse.success(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(@PathVariable Long id) {
        log.debug("DELETE /api/comments/{}", id);
        commentService.deleteComment(id);
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .message("Comment deleted")
                .success(true)
                .build();
        return ResponseEntity.ok(response);
    }
}
