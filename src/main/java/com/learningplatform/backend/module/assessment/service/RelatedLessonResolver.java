package com.learningplatform.backend.module.assessment.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.learningplatform.backend.module.assessment.dto.RelatedLessonDto;
import com.learningplatform.backend.module.menu.model.ModuleMenu;
import com.learningplatform.backend.module.menu.model.ModuleMenuLanguage;
import com.learningplatform.backend.module.menu.repository.ModuleMenuLanguageRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Batch-resolves SECTION ModuleMenu references into localized lesson navigation links. */
@Component
@Profile({"oracle", "mysql"})
public class RelatedLessonResolver {

    private final ModuleMenuLanguageRepository menuLanguages;

    public RelatedLessonResolver(ModuleMenuLanguageRepository menuLanguages) {
        this.menuLanguages = menuLanguages;
    }

    public Map<Long, RelatedLessonDto> resolveByMenuId(List<ModuleMenu> sectionMenus, String languageCode) {
        if (sectionMenus.isEmpty()) {
            return Map.of();
        }
        Set<Long> menuIds = new LinkedHashSet<>();
        for (ModuleMenu section : sectionMenus) {
            if (!Boolean.TRUE.equals(section.getActive())) {
                continue;
            }
            ModuleMenu chapter = section.getParentMenu();
            if (chapter == null || !Boolean.TRUE.equals(chapter.getActive())) {
                continue;
            }
            menuIds.add(section.getId());
            menuIds.add(chapter.getId());
        }
        if (menuIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, String> titles = menuLanguages
                .findVisibleByMenuIdsAndLanguage(new ArrayList<>(menuIds), languageCode)
                .stream()
                .collect(Collectors.toMap(
                        translation -> translation.getMenu().getId(),
                        ModuleMenuLanguage::getTitle,
                        (first, ignored) -> first));

        Map<Long, RelatedLessonDto> resolved = new java.util.LinkedHashMap<>();
        for (ModuleMenu section : sectionMenus) {
            if (!Boolean.TRUE.equals(section.getActive())) {
                continue;
            }
            ModuleMenu chapter = section.getParentMenu();
            if (chapter == null || !Boolean.TRUE.equals(chapter.getActive())) {
                continue;
            }
            String sectionTitle = titles.get(section.getId());
            String chapterTitle = titles.get(chapter.getId());
            if (sectionTitle == null || chapterTitle == null) {
                continue;
            }
            resolved.putIfAbsent(section.getId(), new RelatedLessonDto(
                    section.getId(),
                    chapter.getSlug(),
                    section.getSlug(),
                    chapterTitle,
                    sectionTitle));
        }
        return resolved;
    }
}
