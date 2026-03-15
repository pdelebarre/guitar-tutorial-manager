package com.pdelebarre.guitartutorial.dto;

import com.pdelebarre.guitartutorial.entity.UserPreference;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SongDto {

    private Long id;
    private String slug;
    private String title;
    private String artist;
    private String videoPath;
    private boolean hasSrt;
    private boolean hasPdf;
    private String genre;
    private Integer durationSeconds;
    private UserPreference preference;
    private LocalDateTime createdAt;
}
