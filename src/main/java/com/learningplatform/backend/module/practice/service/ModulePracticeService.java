package com.learningplatform.backend.module.practice.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.learningplatform.backend.module.core.model.LearningModule;
import com.learningplatform.backend.module.core.service.ModuleApiRequestValidator;
import com.learningplatform.backend.module.core.service.ModuleCoreService;
import com.learningplatform.backend.module.menu.model.MenuNodeType;
import com.learningplatform.backend.module.menu.model.ModuleMenu;
import com.learningplatform.backend.module.menu.model.ModuleMenuLanguage;
import com.learningplatform.backend.module.menu.repository.ModuleMenuLanguageRepository;
import com.learningplatform.backend.module.practice.dto.ModulePracticeListDto;
import com.learningplatform.backend.module.practice.dto.PracticeItemDto;
import com.learningplatform.backend.module.practice.dto.PracticeRelatedMenuDto;
import com.learningplatform.backend.module.practice.model.ModulePracticeLanguage;
import com.learningplatform.backend.module.practice.model.ModulePracticeRelatedMenu;
import com.learningplatform.backend.module.practice.repository.ModulePracticeLanguageRepository;
import com.learningplatform.backend.module.practice.repository.ModulePracticeRelatedMenuRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Profile({"oracle", "mysql"})
@Transactional(readOnly = true)
public class ModulePracticeService {

    private final ModuleCoreService modules;
    private final ModulePracticeLanguageRepository translations;
    private final ModulePracticeRelatedMenuRepository relatedMenus;
    private final ModuleMenuLanguageRepository menuLanguages;

    public ModulePracticeService(
            ModuleCoreService modules,
            ModulePracticeLanguageRepository translations,
            ModulePracticeRelatedMenuRepository relatedMenus,
            ModuleMenuLanguageRepository menuLanguages) {
        this.modules = modules;
        this.translations = translations;
        this.relatedMenus = relatedMenus;
        this.menuLanguages = menuLanguages;
    }

    public ModulePracticeListDto getPractices(String moduleSlug, String languageCode) {
        ModuleApiRequestValidator.validateLanguageCode(languageCode);
        LearningModule module = modules.getVisibleModule(moduleSlug);
        List<ModulePracticeLanguage> rows =
                translations.findVisibleByModuleAndLanguage(module.getId(), languageCode);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Module practice not found");
        }
        Map<Long, List<PracticeRelatedMenuDto>> relatedByPractice =
                resolveRelatedMenus(rows, languageCode);
        List<PracticeItemDto> items = rows.stream()
                .map(row -> toDto(row, relatedByPractice.getOrDefault(row.getPractice().getId(), List.of())))
                .toList();
        return new ModulePracticeListDto(module.getSlug(), languageCode, items);
    }

    public PracticeItemDto getPracticeDetail(String moduleSlug, String practiceKey, String languageCode) {
        ModuleApiRequestValidator.validateSlug(practiceKey, 150);
        ModuleApiRequestValidator.validateLanguageCode(languageCode);
        LearningModule module = modules.getVisibleModule(moduleSlug);
        ModulePracticeLanguage row = translations
                .findVisibleByModuleAndKeyAndLanguage(module.getId(), practiceKey, languageCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Module practice not found"));
        Map<Long, List<PracticeRelatedMenuDto>> relatedByPractice =
                resolveRelatedMenus(List.of(row), languageCode);
        return toDto(row, relatedByPractice.getOrDefault(row.getPractice().getId(), List.of()));
    }

    private PracticeItemDto toDto(
            ModulePracticeLanguage row, List<PracticeRelatedMenuDto> targets) {
        return new PracticeItemDto(
                row.getPractice().getId(),
                row.getPractice().getPracticeKey(),
                row.getTitle(),
                row.getContent(),
                row.getPractice().getSortOrder(),
                targets);
    }

    private Map<Long, List<PracticeRelatedMenuDto>> resolveRelatedMenus(
            List<ModulePracticeLanguage> rows, String languageCode) {
        List<Long> practiceIds = rows.stream()
                .map(row -> row.getPractice().getId())
                .toList();
        if (practiceIds.isEmpty()) {
            return Map.of();
        }
        List<ModulePracticeRelatedMenu> links = relatedMenus.findByPracticeIds(practiceIds);
        if (links.isEmpty()) {
            return Map.of();
        }

        Set<Long> menuIds = new LinkedHashSet<>();
        for (ModulePracticeRelatedMenu link : links) {
            ModuleMenu menu = link.getMenu();
            if (!Boolean.TRUE.equals(menu.getActive())) {
                continue;
            }
            if (link.getMenuNodeType() == MenuNodeType.CHAPTER) {
                menuIds.add(menu.getId());
            } else if (link.getMenuNodeType() == MenuNodeType.SECTION) {
                ModuleMenu parent = menu.getParentMenu();
                if (parent == null || !Boolean.TRUE.equals(parent.getActive())) {
                    continue;
                }
                menuIds.add(menu.getId());
                menuIds.add(parent.getId());
            }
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

        Map<Long, List<PracticeRelatedMenuDto>> grouped = new LinkedHashMap<>();
        for (ModulePracticeRelatedMenu link : links) {
            ModuleMenu menu = link.getMenu();
            if (!Boolean.TRUE.equals(menu.getActive())) {
                continue;
            }
            PracticeRelatedMenuDto dto = null;
            if (link.getMenuNodeType() == MenuNodeType.CHAPTER) {
                String chapterTitle = titles.get(menu.getId());
                if (chapterTitle != null) {
                    dto = new PracticeRelatedMenuDto(
                            menu.getId(),
                            MenuNodeType.CHAPTER.name(),
                            menu.getSlug(),
                            null,
                            chapterTitle,
                            null);
                }
            } else if (link.getMenuNodeType() == MenuNodeType.SECTION) {
                ModuleMenu chapter = menu.getParentMenu();
                if (chapter != null && Boolean.TRUE.equals(chapter.getActive())) {
                    String chapterTitle = titles.get(chapter.getId());
                    String sectionTitle = titles.get(menu.getId());
                    if (chapterTitle != null && sectionTitle != null) {
                        dto = new PracticeRelatedMenuDto(
                                menu.getId(),
                                MenuNodeType.SECTION.name(),
                                chapter.getSlug(),
                                menu.getSlug(),
                                chapterTitle,
                                sectionTitle);
                    }
                }
            }
            if (dto != null) {
                grouped.computeIfAbsent(link.getPractice().getId(), ignored -> new ArrayList<>())
                        .add(dto);
            }
        }
        return grouped;
    }
}
