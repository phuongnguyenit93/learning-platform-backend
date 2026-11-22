package com.learningplatform.backend.topic.dto;

import com.learningplatform.backend.topic.model.TopicStatus;

/** Status is optional for legacy clients; omitted status leaves existing topics unchanged. */
public record TopicMutationRequest(String code, String slug, String name, String description,
                                   TopicStatus status) {
}
