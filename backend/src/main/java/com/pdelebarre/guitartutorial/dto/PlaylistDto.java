package com.pdelebarre.guitartutorial.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaylistDto {

    private Long id;
    private String name;
    private String description;
    private List<PlaylistItemDto> items;
    private LocalDateTime createdAt;
}
