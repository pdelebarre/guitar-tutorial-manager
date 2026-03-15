package com.pdelebarre.guitartutorial.repository;

import com.pdelebarre.guitartutorial.entity.PdfAnnotation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PdfAnnotationRepository extends JpaRepository<PdfAnnotation, Long> {

    List<PdfAnnotation> findBySongSlug(String songSlug);
}
