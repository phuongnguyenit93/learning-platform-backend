package com.learningplatform.backend.module.practice.controller;

import com.learningplatform.backend.module.practice.dto.ModulePracticeListDto;
import com.learningplatform.backend.module.practice.dto.PracticeItemDto;
import com.learningplatform.backend.module.practice.service.ModulePracticeService;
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
public class ModulePracticeController {

    private final ModulePracticeService practices;

    public ModulePracticeController(ModulePracticeService practices) {
        this.practices = practices;
    }

    @GetMapping(value = "/{moduleSlug}/practice", produces = MediaType.APPLICATION_JSON_VALUE)
    public ModulePracticeListDto getPractices(
            @PathVariable String moduleSlug,
            @RequestParam("lang") String languageCode) {
        return practices.getPractices(moduleSlug, languageCode);
    }

    @GetMapping(value = "/{moduleSlug}/practice/{practiceKey}", produces = MediaType.APPLICATION_JSON_VALUE)
    public PracticeItemDto getPracticeDetail(
            @PathVariable String moduleSlug,
            @PathVariable String practiceKey,
            @RequestParam("lang") String languageCode) {
        return practices.getPracticeDetail(moduleSlug, practiceKey, languageCode);
    }
}
