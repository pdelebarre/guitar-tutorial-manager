package com.pdelebarre.guitartutorial.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "pdf_annotations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PdfAnnotation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
