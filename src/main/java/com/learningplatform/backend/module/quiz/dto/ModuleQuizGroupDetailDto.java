package com.learningplatform.backend.module.quiz.dto;

import java.util.List;

public record ModuleQuizGroupDetailDto(
        String slug,
        String languageCode,
        Integer groupNo,
        String groupName,
        List<QuizQuestionDto> questions) {
}
