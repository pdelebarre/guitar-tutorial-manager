package com.pdelebarre.guitartutorial.controller;

import com.pdelebarre.guitartutorial.dto.ApiResponse;
import com.pdelebarre.guitartutorial.entity.PdfAnnotation;
import com.pdelebarre.guitartutorial.service.PdfAnnotationService;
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
@RequestMapping("/api/annotations")
@RequiredArgsConstructor
public class PdfAnnotationController {

    private final PdfAnnotationService pdfAnnotationService;

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<List<PdfAnnotation>>> getAnnotations(@PathVariable String slug) {
        log.debug("GET /api/annotations/{}", slug);
        List<PdfAnnotation> annotations = pdfAnnotationService.getAnnotationsBySong(slug);
        return ResponseEntity.ok(ApiResponse.success(annotations));
    }

    @PostMapping("/{slug}")
    public ResponseEntity<ApiResponse<PdfAnnotation>> addAnnotation(
            @PathVariable String slug,
            @RequestBody PdfAnnotation annotation) {
        log.debug("POST /api/annotations/{}", slug);
        PdfAnnotation saved = pdfAnnotationService.addAnnotation(slug, annotation);
        return ResponseEntity.ok(ApiResponse.success(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PdfAnnotation>> updateAnnotation(
            @PathVariable Long id,
            @RequestBody PdfAnnotation annotation) {
        log.debug("PUT /api/annotations/{}", id);
        PdfAnnotation updated = pdfAnnotationService.updateAnnotation(id, annotation);
        return ResponseEntity.ok(ApiResponse.success(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAnnotation(@PathVariable Long id) {
        log.debug("DELETE /api/annotations/{}", id);
        pdfAnnotationService.deleteAnnotation(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @GetMapping("/{slug}/export")
    public ResponseEntity<ApiResponse<List<PdfAnnotation>>> exportAnnotations(@PathVariable String slug) {
        log.debug("GET /api/annotations/{}/export", slug);
        List<PdfAnnotation> annotations = pdfAnnotationService.exportAnnotations(slug);
        return ResponseEntity.ok(ApiResponse.success(annotations));
    }
}
