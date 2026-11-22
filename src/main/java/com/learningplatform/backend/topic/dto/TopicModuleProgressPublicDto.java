package com.learningplatform.backend.topic.dto;

/** Public readiness counts deliberately omit the two ADMIN-only categories. */
public record TopicModuleProgressPublicDto(Long topicId, long totalModules, long completedModules) {
}
