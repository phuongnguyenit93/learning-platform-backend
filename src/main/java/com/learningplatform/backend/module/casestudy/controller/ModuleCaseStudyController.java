package com.learningplatform.backend.module.casestudy.controller;

import com.learningplatform.backend.module.assessment.dto.ModuleAssessmentGroupsDto;
import com.learningplatform.backend.module.casestudy.dto.ModuleCaseStudyGroupDetailDto;
import com.learningplatform.backend.module.casestudy.service.ModuleCaseStudyService;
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
public class ModuleCaseStudyController {

    private final ModuleCaseStudyService caseStudies;

    public ModuleCaseStudyController(ModuleCaseStudyService caseStudies) {
        this.caseStudies = caseStudies;
    }

    @GetMapping(value = "/{moduleSlug}/casestudy/groups", produces = MediaType.APPLICATION_JSON_VALUE)
    public ModuleAssessmentGroupsDto getGroups(
            @PathVariable String moduleSlug,
            @RequestParam("lang") String languageCode) {
        return caseStudies.getGroups(moduleSlug, languageCode);
    }

    @GetMapping(value = "/{moduleSlug}/casestudy/groups/{groupNo}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ModuleCaseStudyGroupDetailDto getGroupDetail(
            @PathVariable String moduleSlug,
            @PathVariable Integer groupNo,
            @RequestParam("lang") String languageCode) {
        return caseStudies.getGroupDetail(moduleSlug, groupNo, languageCode);
    }
}
