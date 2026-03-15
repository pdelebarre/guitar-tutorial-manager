package com.pdelebarre.guitartutorial.service;

import com.pdelebarre.guitartutorial.entity.PdfAnnotation;
import com.pdelebarre.guitartutorial.exception.ResourceNotFoundException;
import com.pdelebarre.guitartutorial.repository.PdfAnnotationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PdfAnnotationService {

    private final PdfAnnotationRepository pdfAnnotationRepository;

    public List<PdfAnnotation> getAnnotationsBySong(String songSlug) {
        log.debug("Fetching PDF annotations for song: {}", songSlug);
        return pdfAnnotationRepository.findBySongSlug(songSlug);
    }

    public PdfAnnotation addAnnotation(String songSlug, PdfAnnotation annotation) {
        log.debug("Adding annotation to song: {}", songSlug);
        annotation.setSongSlug(songSlug);
        return pdfAnnotationRepository.save(annotation);
    }

    public PdfAnnotation updateAnnotation(Long id, PdfAnnotation annotation) {
        log.debug("Updating annotation with id: {}", id);
        PdfAnnotation existing = pdfAnnotationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PdfAnnotation not found with id: " + id));
        existing.setPageNumber(annotation.getPageNumber());
        existing.setX(annotation.getX());
        existing.setY(annotation.getY());
        existing.setWidth(annotation.getWidth());
        existing.setHeight(annotation.getHeight());
        existing.setType(annotation.getType());
        existing.setContent(annotation.getContent());
        existing.setColor(annotation.getColor());
        return pdfAnnotationRepository.save(existing);
    }

    public void deleteAnnotation(Long id) {
        log.debug("Deleting annotation with id: {}", id);
        pdfAnnotationRepository.deleteById(id);
    }

    public List<PdfAnnotation> exportAnnotations(String songSlug) {
        log.debug("Exporting annotations for song: {}", songSlug);
        return pdfAnnotationRepository.findBySongSlug(songSlug);
    }
}
