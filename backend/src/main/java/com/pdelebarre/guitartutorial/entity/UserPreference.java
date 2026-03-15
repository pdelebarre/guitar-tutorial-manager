package com.pdelebarre.guitartutorial.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_preferences")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String songSlug;

    private Integer level;

    private Boolean favorite;

    private String customTitle;

    private LocalDateTime lastWatched;

    private Integer watchCount;

    private String notes;
}
