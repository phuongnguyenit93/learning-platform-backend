package com.learningplatform.backend.topic.dto;

/** Full per-Topic module readiness breakdown, visible only to ADMIN. */
public record TopicModuleProgressDto(
        Long topicId, long totalModules, long completedModules,
        long partialModules, long notStartedModules) {

    public TopicModuleProgressPublicDto publicView() {
        return new TopicModuleProgressPublicDto(topicId, totalModules, completedModules);
    }
}
