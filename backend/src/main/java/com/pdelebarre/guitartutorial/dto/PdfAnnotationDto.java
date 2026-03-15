package com.pdelebarre.guitartutorial.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PdfAnnotationDto {

    private Long id;
    private String songSlug;
    private Integer pageNumber;
    private Float x;
    private Float y;
    private Float width;
    private Float height;
    private String type;
    private String content;
    private String color;
    private LocalDateTime createdAt;
}
