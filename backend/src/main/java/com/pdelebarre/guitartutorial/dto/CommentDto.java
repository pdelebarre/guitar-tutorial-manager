package com.pdelebarre.guitartutorial.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentDto {

    private Long id;
    private String songSlug;
    private String content;
    private Integer timestampSeconds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
