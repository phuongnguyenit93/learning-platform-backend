package com.learningplatform.backend.module.interview.dto;

import java.util.List;

public record ModuleInterviewGroupDetailDto(
        String slug,
        String languageCode,
        Integer groupNo,
        String groupName,
        List<InterviewQuestionDto> questions) {
}
