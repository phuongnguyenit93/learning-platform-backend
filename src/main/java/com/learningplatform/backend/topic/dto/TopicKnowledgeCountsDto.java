package com.learningplatform.backend.topic.dto;

import java.util.Map;

/** Lightweight localized counts for the visible Modules of one Topic. */
public record TopicKnowledgeCountsDto(
        String languageCode,
        Map<String, Long> counts) {
}
