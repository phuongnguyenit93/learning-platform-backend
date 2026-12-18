package com.learningplatform.backend.module.practice.dto;

import java.util.List;

public record ModulePracticeListDto(
        String slug,
        String language,
        List<PracticeItemDto> practices) {
}
