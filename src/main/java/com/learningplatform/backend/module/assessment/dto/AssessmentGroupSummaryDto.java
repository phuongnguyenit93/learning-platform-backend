package com.learningplatform.backend.module.assessment.dto;

/** Lightweight summary of one Quiz, Interview, or Case Study group. */
public record AssessmentGroupSummaryDto(
        Long id,
        Integer groupNo,
        String groupName,
        Integer sortOrder,
        int itemCount) {
}
