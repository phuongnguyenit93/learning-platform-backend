package com.learningplatform.backend.module.casestudy.dto;

import java.util.List;

import com.learningplatform.backend.module.assessment.dto.RelatedLessonDto;

public record CaseStudyItemDto(
        Long id,
        Integer itemIndex,
        String situation,
        String resolve,
        String knowledge,
        String answer,
        List<RelatedLessonDto> relatedLessons) {
}
