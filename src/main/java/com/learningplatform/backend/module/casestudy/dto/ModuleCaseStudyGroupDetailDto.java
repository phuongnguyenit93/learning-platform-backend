package com.learningplatform.backend.module.casestudy.dto;

import java.util.List;

public record ModuleCaseStudyGroupDetailDto(
        String slug,
        String languageCode,
        Integer groupNo,
        String groupName,
        List<CaseStudyItemDto> cases) {
}
