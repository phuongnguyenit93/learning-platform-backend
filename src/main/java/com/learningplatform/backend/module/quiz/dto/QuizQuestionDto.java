package com.learningplatform.backend.module.quiz.dto;

import java.util.List;

import com.learningplatform.backend.module.assessment.dto.RelatedLessonDto;

public record QuizQuestionDto(
        Long id,
        Integer itemIndex,
        String question,
        String correctAnswerId,
        List<QuizOptionDto> answers,
        List<RelatedLessonDto> relatedLessons) {
}
