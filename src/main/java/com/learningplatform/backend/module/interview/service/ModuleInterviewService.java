package com.learningplatform.backend.module.interview.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.learningplatform.backend.module.assessment.dto.AssessmentGroupSummaryDto;
import com.learningplatform.backend.module.assessment.dto.ModuleAssessmentGroupsDto;
import com.learningplatform.backend.module.assessment.dto.RelatedLessonDto;
import com.learningplatform.backend.module.assessment.service.RelatedLessonResolver;
import com.learningplatform.backend.module.core.model.LearningModule;
import com.learningplatform.backend.module.core.service.ModuleApiRequestValidator;
import com.learningplatform.backend.module.core.service.ModuleCoreService;
import com.learningplatform.backend.module.interview.dto.InterviewQuestionDto;
import com.learningplatform.backend.module.interview.dto.ModuleInterviewGroupDetailDto;
import com.learningplatform.backend.module.interview.model.ModuleInterviewGroupLanguage;
import com.learningplatform.backend.module.interview.model.ModuleInterviewLanguage;
import com.learningplatform.backend.module.interview.model.ModuleInterviewRelatedMenu;
import com.learningplatform.backend.module.interview.repository.ModuleInterviewGroupLanguageRepository;
import com.learningplatform.backend.module.interview.repository.ModuleInterviewLanguageRepository;
import com.learningplatform.backend.module.interview.repository.ModuleInterviewRelatedMenuRepository;
import com.learningplatform.backend.module.menu.model.ModuleMenu;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Profile({"oracle", "mysql"})
@Transactional(readOnly = true)
public class ModuleInterviewService {

    private final ModuleCoreService modules;
    private final ModuleInterviewGroupLanguageRepository groupTranslations;
    private final ModuleInterviewLanguageRepository interviewTranslations;
    private final ModuleInterviewRelatedMenuRepository relatedMenus;
    private final RelatedLessonResolver relatedLessonResolver;

    public ModuleInterviewService(
            ModuleCoreService modules,
            ModuleInterviewGroupLanguageRepository groupTranslations,
            ModuleInterviewLanguageRepository interviewTranslations,
            ModuleInterviewRelatedMenuRepository relatedMenus,
            RelatedLessonResolver relatedLessonResolver) {
        this.modules = modules;
        this.groupTranslations = groupTranslations;
        this.interviewTranslations = interviewTranslations;
        this.relatedMenus = relatedMenus;
        this.relatedLessonResolver = relatedLessonResolver;
    }

    public ModuleAssessmentGroupsDto getGroups(String moduleSlug, String languageCode) {
        ModuleApiRequestValidator.validateLanguageCode(languageCode);
        LearningModule module = modules.getVisibleModule(moduleSlug);

        List<ModuleInterviewGroupLanguage> visibleGroups = groupTranslations
                .findVisibleByModuleAndLanguage(module.getId(), languageCode);
        if (visibleGroups.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Module interview not found");
        }

        Map<Long, Integer> countsByGroup = new HashMap<>();
        for (Object[] row : groupTranslations.countVisibleQuestionsByGroup(module.getId(), languageCode)) {
            countsByGroup.put(((Number) row[0]).longValue(), ((Number) row[1]).intValue());
        }

        int total = 0;
        List<AssessmentGroupSummaryDto> summaries = new ArrayList<>(visibleGroups.size());
        for (ModuleInterviewGroupLanguage gl : visibleGroups) {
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

    public ModuleInterviewGroupDetailDto getGroupDetail(String moduleSlug, Integer groupNo, String languageCode) {
        ModuleApiRequestValidator.validateLanguageCode(languageCode);
        if (groupNo == null || groupNo < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid interview group number");
        }
        LearningModule module = modules.getVisibleModule(moduleSlug);
        ModuleInterviewGroupLanguage groupLang = groupTranslations
                .findVisibleByModuleAndGroupNoAndLanguage(module.getId(), groupNo, languageCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Interview group not found"));

        List<ModuleInterviewLanguage> questionRows = interviewTranslations
                .findVisibleByGroupAndLanguage(groupLang.getGroup().getId(), languageCode);
        if (questionRows.isEmpty()) {
            return new ModuleInterviewGroupDetailDto(
                    module.getSlug(), languageCode, groupNo, groupLang.getGroupName(), List.of());
        }

        List<Long> interviewIds = questionRows.stream().map(q -> q.getInterview().getId()).toList();
        List<ModuleInterviewRelatedMenu> relRows = relatedMenus.findByInterviewIdsWithMenu(interviewIds);
        List<ModuleMenu> sectionMenus = relRows.stream().map(ModuleInterviewRelatedMenu::getMenu).toList();
        Map<Long, RelatedLessonDto> lessonsByMenuId = relatedLessonResolver.resolveByMenuId(sectionMenus, languageCode);

        Map<Long, List<RelatedLessonDto>> relatedByInterview = new HashMap<>();
        for (ModuleInterviewRelatedMenu rel : relRows) {
            RelatedLessonDto dto = lessonsByMenuId.get(rel.getId().getMenuId());
            if (dto != null) {
                relatedByInterview.computeIfAbsent(rel.getId().getInterviewId(), ignored -> new ArrayList<>()).add(dto);
            }
        }

        List<InterviewQuestionDto> questions = new ArrayList<>(questionRows.size());
        for (ModuleInterviewLanguage row : questionRows) {
            Long iid = row.getInterview().getId();
            questions.add(new InterviewQuestionDto(
                    iid,
                    row.getInterview().getItemIndex(),
                    row.getQuestion(),
                    row.getKnowledge(),
                    row.getAnswer(),
                    relatedByInterview.getOrDefault(iid, List.of())));
        }

        return new ModuleInterviewGroupDetailDto(
                module.getSlug(), languageCode, groupNo, groupLang.getGroupName(), questions);
    }
}
