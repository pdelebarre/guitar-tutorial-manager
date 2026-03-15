package com.pdelebarre.guitartutorial.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaylistItemDto {

    private Long id;
    private String songSlug;
    private String songTitle;
    private Integer position;
}
