package com.learningplatform.backend.module.interview.dto;

import java.util.List;

import com.learningplatform.backend.module.assessment.dto.RelatedLessonDto;

public record InterviewQuestionDto(
        Long id,
        Integer itemIndex,
        String question,
        String knowledge,
        String answer,
        List<RelatedLessonDto> relatedLessons) {
}
