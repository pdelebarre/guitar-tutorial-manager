package com.pdelebarre.guitartutorial.service;

import com.pdelebarre.guitartutorial.entity.PdfAnnotation;
import com.pdelebarre.guitartutorial.exception.ResourceNotFoundException;
import com.pdelebarre.guitartutorial.repository.PdfAnnotationRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnnotationServiceTest {

    @Mock
    private PdfAnnotationRepository pdfAnnotationRepository;

    @InjectMocks
    private PdfAnnotationService pdfAnnotationService;

    private PdfAnnotation buildAnnotation(Long id, String songSlug, int pageNumber, String type, String content) {
        return PdfAnnotation.builder()
                .id(id)
                .songSlug(songSlug)
                .pageNumber(pageNumber)
                .x(10.0f)
                .y(20.0f)
                .width(100.0f)
                .height(50.0f)
                .type(type)
                .content(content)
                .color("#FF0000")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testGetAnnotationsBySong_returnsAnnotationsForSong() {
        PdfAnnotation ann1 = buildAnnotation(1L, "wonderwall", 1, "highlight", "Section 1");
        PdfAnnotation ann2 = buildAnnotation(2L, "wonderwall", 2, "note", "Remember this chord");
        when(pdfAnnotationRepository.findBySongSlug("wonderwall"))
                .thenReturn(Arrays.asList(ann1, ann2));

        List<PdfAnnotation> result = pdfAnnotationService.getAnnotationsBySong("wonderwall");

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getSongSlug()).isEqualTo("wonderwall");
        assertThat(result.get(1).getType()).isEqualTo("note");
        verify(pdfAnnotationRepository, times(1)).findBySongSlug("wonderwall");
    }

    @Test
    void testGetAnnotationsBySong_returnsEmptyList_whenNoAnnotations() {
        when(pdfAnnotationRepository.findBySongSlug("no-annotations"))
                .thenReturn(List.of());

        List<PdfAnnotation> result = pdfAnnotationService.getAnnotationsBySong("no-annotations");

        assertThat(result).isEmpty();
    }

    @Test
    void testAddAnnotation_savesAnnotationWithSongSlug() {
        PdfAnnotation annotation = buildAnnotation(null, null, 1, "highlight", "Section 1");
        PdfAnnotation saved = buildAnnotation(1L, "wonderwall", 1, "highlight", "Section 1");
        when(pdfAnnotationRepository.save(any(PdfAnnotation.class))).thenReturn(saved);

        PdfAnnotation result = pdfAnnotationService.addAnnotation("wonderwall", annotation);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(annotation.getSongSlug()).isEqualTo("wonderwall");
        verify(pdfAnnotationRepository, times(1)).save(annotation);
    }

    @Test
    void testAddAnnotation_overridesSongSlug() {
        PdfAnnotation annotation = buildAnnotation(null, "wrong-slug", 1, "note", "Note text");
        PdfAnnotation saved = buildAnnotation(1L, "correct-slug", 1, "note", "Note text");
        when(pdfAnnotationRepository.save(any(PdfAnnotation.class))).thenReturn(saved);

        pdfAnnotationService.addAnnotation("correct-slug", annotation);

        assertThat(annotation.getSongSlug()).isEqualTo("correct-slug");
    }

    @Test
    void testUpdateAnnotation_updatesAllFields() {
        PdfAnnotation existing = buildAnnotation(1L, "wonderwall", 1, "highlight", "Old content");
        PdfAnnotation update = PdfAnnotation.builder()
                .pageNumber(3)
                .x(50.0f)
                .y(60.0f)
                .width(200.0f)
                .height(100.0f)
                .type("note")
                .content("New content")
                .color("#00FF00")
                .build();

        when(pdfAnnotationRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(pdfAnnotationRepository.save(existing)).thenReturn(existing);

        PdfAnnotation result = pdfAnnotationService.updateAnnotation(1L, update);

        assertThat(existing.getPageNumber()).isEqualTo(3);
        assertThat(existing.getX()).isEqualTo(50.0f);
        assertThat(existing.getY()).isEqualTo(60.0f);
        assertThat(existing.getWidth()).isEqualTo(200.0f);
        assertThat(existing.getHeight()).isEqualTo(100.0f);
        assertThat(existing.getType()).isEqualTo("note");
        assertThat(existing.getContent()).isEqualTo("New content");
        assertThat(existing.getColor()).isEqualTo("#00FF00");
        verify(pdfAnnotationRepository, times(1)).save(existing);
    }

    @Test
    void testUpdateAnnotation_throwsException_whenNotFound() {
        PdfAnnotation update = buildAnnotation(null, null, 1, "note", "Content");
        when(pdfAnnotationRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pdfAnnotationService.updateAnnotation(999L, update))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void testDeleteAnnotation_deletesById() {
        doNothing().when(pdfAnnotationRepository).deleteById(1L);

        pdfAnnotationService.deleteAnnotation(1L);

        verify(pdfAnnotationRepository, times(1)).deleteById(1L);
    }

    @Test
    void testExportAnnotations_returnsAnnotationsForSong() {
        PdfAnnotation ann1 = buildAnnotation(1L, "wonderwall", 1, "highlight", "Section 1");
        PdfAnnotation ann2 = buildAnnotation(2L, "wonderwall", 2, "note", "Note here");
        when(pdfAnnotationRepository.findBySongSlug("wonderwall"))
                .thenReturn(Arrays.asList(ann1, ann2));

        List<PdfAnnotation> result = pdfAnnotationService.exportAnnotations("wonderwall");

        assertThat(result).hasSize(2);
        verify(pdfAnnotationRepository, times(1)).findBySongSlug("wonderwall");
    }

    @Test
    void testExportAnnotations_returnsEmptyList_whenNoAnnotations() {
        when(pdfAnnotationRepository.findBySongSlug("no-annotations"))
                .thenReturn(List.of());

        List<PdfAnnotation> result = pdfAnnotationService.exportAnnotations("no-annotations");

        assertThat(result).isEmpty();
    }
}
