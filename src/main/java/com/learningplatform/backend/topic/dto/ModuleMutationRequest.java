package com.learningplatform.backend.topic.dto;

/** Module identity metadata update. Placement, Topic, active and service name are immutable here. */
public record ModuleMutationRequest(String name, String slug, String revision) { }
