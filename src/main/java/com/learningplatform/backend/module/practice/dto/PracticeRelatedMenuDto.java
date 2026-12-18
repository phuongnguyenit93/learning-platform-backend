package com.learningplatform.backend.module.practice.dto;

public record PracticeRelatedMenuDto(
        Long menuId,
        String nodeType,
        String chapterSlug,
        String sectionSlug,
        String chapterTitle,
        String sectionTitle) {
}
