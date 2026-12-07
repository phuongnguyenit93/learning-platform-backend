package com.learningplatform.backend.module.casestudy.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.learningplatform.backend.module.assessment.dto.AssessmentGroupSummaryDto;
import com.learningplatform.backend.module.assessment.dto.ModuleAssessmentGroupsDto;
import com.learningplatform.backend.module.assessment.dto.RelatedLessonDto;
import com.learningplatform.backend.module.assessment.service.RelatedLessonResolver;
import com.learningplatform.backend.module.casestudy.dto.CaseStudyItemDto;
import com.learningplatform.backend.module.casestudy.dto.ModuleCaseStudyGroupDetailDto;
import com.learningplatform.backend.module.casestudy.model.ModuleCaseStudyGroupLanguage;
import com.learningplatform.backend.module.casestudy.model.ModuleCaseStudyLanguage;
import com.learningplatform.backend.module.casestudy.model.ModuleCaseStudyRelatedMenu;
import com.learningplatform.backend.module.casestudy.repository.ModuleCaseStudyGroupLanguageRepository;
import com.learningplatform.backend.module.casestudy.repository.ModuleCaseStudyLanguageRepository;
import com.learningplatform.backend.module.casestudy.repository.ModuleCaseStudyRelatedMenuRepository;
import com.learningplatform.backend.module.core.model.LearningModule;
import com.learningplatform.backend.module.core.service.ModuleApiRequestValidator;
import com.learningplatform.backend.module.core.service.ModuleCoreService;
import com.learningplatform.backend.module.menu.model.ModuleMenu;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Profile({"oracle", "mysql"})
@Transactional(readOnly = true)
public class ModuleCaseStudyService {

    private final ModuleCoreService modules;
    private final ModuleCaseStudyGroupLanguageRepository groupTranslations;
    private final ModuleCaseStudyLanguageRepository caseTranslations;
    private final ModuleCaseStudyRelatedMenuRepository relatedMenus;
    private final RelatedLessonResolver relatedLessonResolver;

    public ModuleCaseStudyService(
            ModuleCoreService modules,
            ModuleCaseStudyGroupLanguageRepository groupTranslations,
            ModuleCaseStudyLanguageRepository caseTranslations,
            ModuleCaseStudyRelatedMenuRepository relatedMenus,
            RelatedLessonResolver relatedLessonResolver) {
        this.modules = modules;
        this.groupTranslations = groupTranslations;
        this.caseTranslations = caseTranslations;
        this.relatedMenus = relatedMenus;
        this.relatedLessonResolver = relatedLessonResolver;
    }

    public ModuleAssessmentGroupsDto getGroups(String moduleSlug, String languageCode) {
        ModuleApiRequestValidator.validateLanguageCode(languageCode);
        LearningModule module = modules.getVisibleModule(moduleSlug);

        List<ModuleCaseStudyGroupLanguage> visibleGroups = groupTranslations
                .findVisibleByModuleAndLanguage(module.getId(), languageCode);
        if (visibleGroups.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Module case study not found");
        }

        Map<Long, Integer> countsByGroup = new HashMap<>();
        for (Object[] row : groupTranslations.countVisibleCasesByGroup(module.getId(), languageCode)) {
            countsByGroup.put(((Number) row[0]).longValue(), ((Number) row[1]).intValue());
        }

        int total = 0;
        List<AssessmentGroupSummaryDto> summaries = new ArrayList<>(visibleGroups.size());
        for (ModuleCaseStudyGroupLanguage gl : visibleGroups) {
            int count = countsByGroup.getOrDefault(gl.getGroup().getId(), 0);
            total += count;
            summaries.add(new AssessmentGroupSummaryDto(
                    gl.getGroup().getId(),
                    gl.getGroup().getGroupNo(),
                    gl.getGroupName(),
                    gl.getGroup().getSortOrder(),
                    count));
        }
        return new ModuleAssessmentGroupsDto(module.getSlug(), languageCode, total, summaries);
    }

    public ModuleCaseStudyGroupDetailDto getGroupDetail(String moduleSlug, Integer groupNo, String languageCode) {
        ModuleApiRequestValidator.validateLanguageCode(languageCode);
        if (groupNo == null || groupNo < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid case study group number");
        }
        LearningModule module = modules.getVisibleModule(moduleSlug);
        ModuleCaseStudyGroupLanguage groupLang = groupTranslations
                .findVisibleByModuleAndGroupNoAndLanguage(module.getId(), groupNo, languageCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Case study group not found"));

        List<ModuleCaseStudyLanguage> caseRows = caseTranslations
                .findVisibleByGroupAndLanguage(groupLang.getGroup().getId(), languageCode);
        if (caseRows.isEmpty()) {
            return new ModuleCaseStudyGroupDetailDto(
                    module.getSlug(), languageCode, groupNo, groupLang.getGroupName(), List.of());
        }

        List<Long> caseIds = caseRows.stream().map(c -> c.getCaseStudy().getId()).toList();
        List<ModuleCaseStudyRelatedMenu> relRows = relatedMenus.findByCaseStudyIdsWithMenu(caseIds);
        List<ModuleMenu> sectionMenus = relRows.stream().map(ModuleCaseStudyRelatedMenu::getMenu).toList();
        Map<Long, RelatedLessonDto> lessonsByMenuId = relatedLessonResolver.resolveByMenuId(sectionMenus, languageCode);

        Map<Long, List<RelatedLessonDto>> relatedByCase = new HashMap<>();
        for (ModuleCaseStudyRelatedMenu rel : relRows) {
            RelatedLessonDto dto = lessonsByMenuId.get(rel.getId().getMenuId());
            if (dto != null) {
                relatedByCase.computeIfAbsent(rel.getId().getCaseStudyId(), ignored -> new ArrayList<>()).add(dto);
            }
        }

        List<CaseStudyItemDto> cases = new ArrayList<>(caseRows.size());
        for (ModuleCaseStudyLanguage row : caseRows) {
            Long cid = row.getCaseStudy().getId();
            cases.add(new CaseStudyItemDto(
                    cid,
                    row.getCaseStudy().getItemIndex(),
                    row.getSituation(),
                    row.getResolve(),
                    row.getKnowledge(),
                    row.getAnswer(),
                    relatedByCase.getOrDefault(cid, List.of())));
        }

        return new ModuleCaseStudyGroupDetailDto(
                module.getSlug(), languageCode, groupNo, groupLang.getGroupName(), cases);
    }
}
