package com.learningplatform.backend.topic.controller;

import com.learningplatform.backend.topic.dto.TopicKnowledgeCountsDto;
import com.learningplatform.backend.topic.service.TopicKnowledgeCountsService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile({"oracle", "mysql"})
@RequestMapping("/api/v1/topics/{topicId}/knowledge-counts")
@CrossOrigin(origins = {
        "https://nguyendodinhphuong.name.vn",
        "https://learning-platform.phuongnguyenit93.workers.dev",
        "http://localhost:5173"
})
public class TopicKnowledgeCountsController {

    private final TopicKnowledgeCountsService counts;

    public TopicKnowledgeCountsController(TopicKnowledgeCountsService counts) {
        this.counts = counts;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public TopicKnowledgeCountsDto getCounts(
            @PathVariable Long topicId,
            @RequestParam("lang") String languageCode) {
        return counts.getCounts(topicId, languageCode);
    }
}
