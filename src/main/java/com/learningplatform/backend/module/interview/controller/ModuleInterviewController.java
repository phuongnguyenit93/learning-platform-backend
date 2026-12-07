package com.learningplatform.backend.module.interview.controller;

import com.learningplatform.backend.module.assessment.dto.ModuleAssessmentGroupsDto;
import com.learningplatform.backend.module.interview.dto.ModuleInterviewGroupDetailDto;
import com.learningplatform.backend.module.interview.service.ModuleInterviewService;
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
@RequestMapping("/api/v1/modules")
@CrossOrigin(origins = {
        "https://nguyendodinhphuong.name.vn",
        "https://learning-platform.phuongnguyenit93.workers.dev",
        "http://localhost:5173"
})
public class ModuleInterviewController {

    private final ModuleInterviewService interviews;

    public ModuleInterviewController(ModuleInterviewService interviews) {
        this.interviews = interviews;
    }

    @GetMapping(value = "/{moduleSlug}/interview/groups", produces = MediaType.APPLICATION_JSON_VALUE)
    public ModuleAssessmentGroupsDto getGroups(
            @PathVariable String moduleSlug,
            @RequestParam("lang") String languageCode) {
        return interviews.getGroups(moduleSlug, languageCode);
    }

    @GetMapping(value = "/{moduleSlug}/interview/groups/{groupNo}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ModuleInterviewGroupDetailDto getGroupDetail(
            @PathVariable String moduleSlug,
            @PathVariable Integer groupNo,
            @RequestParam("lang") String languageCode) {
        return interviews.getGroupDetail(moduleSlug, groupNo, languageCode);
    }
}
