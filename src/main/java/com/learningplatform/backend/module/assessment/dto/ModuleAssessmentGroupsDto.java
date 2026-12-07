package com.learningplatform.backend.module.assessment.dto;

import java.util.List;

/** Localized list of assessment groups and total item count for one module. */
public record ModuleAssessmentGroupsDto(
        String slug,
        String languageCode,
        int totalItems,
        List<AssessmentGroupSummaryDto> groups) {
}
