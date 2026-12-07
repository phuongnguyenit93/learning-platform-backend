package com.learningplatform.backend.module.quiz.controller;

import com.learningplatform.backend.module.assessment.dto.ModuleAssessmentGroupsDto;
import com.learningplatform.backend.module.quiz.dto.ModuleQuizGroupDetailDto;
import com.learningplatform.backend.module.quiz.service.ModuleQuizService;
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
public class ModuleQuizController {

    private final ModuleQuizService quizzes;

    public ModuleQuizController(ModuleQuizService quizzes) {
        this.quizzes = quizzes;
    }

    @GetMapping(value = "/{moduleSlug}/quiz/groups", produces = MediaType.APPLICATION_JSON_VALUE)
    public ModuleAssessmentGroupsDto getGroups(
            @PathVariable String moduleSlug,
            @RequestParam("lang") String languageCode) {
        return quizzes.getGroups(moduleSlug, languageCode);
    }

    @GetMapping(value = "/{moduleSlug}/quiz/groups/{groupNo}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ModuleQuizGroupDetailDto getGroupDetail(
            @PathVariable String moduleSlug,
            @PathVariable Integer groupNo,
            @RequestParam("lang") String languageCode) {
        return quizzes.getGroupDetail(moduleSlug, groupNo, languageCode);
    }
}
