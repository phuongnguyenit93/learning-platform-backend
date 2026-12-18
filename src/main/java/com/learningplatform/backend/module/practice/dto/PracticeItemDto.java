package com.learningplatform.backend.module.practice.dto;

import java.util.List;

public record PracticeItemDto(
        Long id,
        String practiceKey,
        String title,
        String content,
        Integer sortOrder,
        List<PracticeRelatedMenuDto> relatedMenus) {
}
