package com.learningplatform.backend.module.assessment.dto;

/** Navigation link to one Knowledge section lesson related to an assessment item. */
public record RelatedLessonDto(
        Long menuId,
        String chapterSlug,
        String sectionSlug,
        String chapterTitle,
        String sectionTitle) {
}
