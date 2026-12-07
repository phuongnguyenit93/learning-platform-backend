package com.learningplatform.backend.module.quiz.service;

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
import com.learningplatform.backend.module.menu.model.ModuleMenu;
import com.learningplatform.backend.module.quiz.dto.ModuleQuizGroupDetailDto;
import com.learningplatform.backend.module.quiz.dto.QuizOptionDto;
import com.learningplatform.backend.module.quiz.dto.QuizQuestionDto;
import com.learningplatform.backend.module.quiz.model.ModuleQuizGroupLanguage;
import com.learningplatform.backend.module.quiz.model.ModuleQuizLanguage;
import com.learningplatform.backend.module.quiz.model.ModuleQuizOptionLanguage;
import com.learningplatform.backend.module.quiz.model.ModuleQuizRelatedMenu;
import com.learningplatform.backend.module.quiz.repository.ModuleQuizGroupLanguageRepository;
import com.learningplatform.backend.module.quiz.repository.ModuleQuizLanguageRepository;
import com.learningplatform.backend.module.quiz.repository.ModuleQuizOptionLanguageRepository;
import com.learningplatform.backend.module.quiz.repository.ModuleQuizRelatedMenuRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Profile({"oracle", "mysql"})
@Transactional(readOnly = true)
public class ModuleQuizService {

    private final ModuleCoreService modules;
    private final ModuleQuizGroupLanguageRepository groupTranslations;
    private final ModuleQuizLanguageRepository quizTranslations;
    private final ModuleQuizOptionLanguageRepository optionTranslations;
    private final ModuleQuizRelatedMenuRepository relatedMenus;
    private final RelatedLessonResolver relatedLessonResolver;

    public ModuleQuizService(
            ModuleCoreService modules,
            ModuleQuizGroupLanguageRepository groupTranslations,
            ModuleQuizLanguageRepository quizTranslations,
            ModuleQuizOptionLanguageRepository optionTranslations,
            ModuleQuizRelatedMenuRepository relatedMenus,
            RelatedLessonResolver relatedLessonResolver) {
        this.modules = modules;
        this.groupTranslations = groupTranslations;
        this.quizTranslations = quizTranslations;
        this.optionTranslations = optionTranslations;
        this.relatedMenus = relatedMenus;
        this.relatedLessonResolver = relatedLessonResolver;
    }

    public ModuleAssessmentGroupsDto getGroups(String moduleSlug, String languageCode) {
        ModuleApiRequestValidator.validateLanguageCode(languageCode);
        LearningModule module = modules.getVisibleModule(moduleSlug);

        List<ModuleQuizGroupLanguage> visibleGroups = groupTranslations
                .findVisibleByModuleAndLanguage(module.getId(), languageCode);
        if (visibleGroups.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Module quiz not found");
        }

        Map<Long, Integer> countsByGroup = new HashMap<>();
        for (Object[] row : groupTranslations.countVisibleQuestionsByGroup(module.getId(), languageCode)) {
            countsByGroup.put(((Number) row[0]).longValue(), ((Number) row[1]).intValue());
        }

        int total = 0;
        List<AssessmentGroupSummaryDto> summaries = new ArrayList<>(visibleGroups.size());
        for (ModuleQuizGroupLanguage gl : visibleGroups) {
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

    public ModuleQuizGroupDetailDto getGroupDetail(String moduleSlug, Integer groupNo, String languageCode) {
        ModuleApiRequestValidator.validateLanguageCode(languageCode);
        if (groupNo == null || groupNo < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid quiz group number");
        }
        LearningModule module = modules.getVisibleModule(moduleSlug);
        ModuleQuizGroupLanguage groupLang = groupTranslations
                .findVisibleByModuleAndGroupNoAndLanguage(module.getId(), groupNo, languageCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz group not found"));

        List<ModuleQuizLanguage> questionRows = quizTranslations
                .findVisibleByGroupAndLanguage(groupLang.getGroup().getId(), languageCode);
        if (questionRows.isEmpty()) {
            return new ModuleQuizGroupDetailDto(
                    module.getSlug(), languageCode, groupNo, groupLang.getGroupName(), List.of());
        }

        List<Long> quizIds = questionRows.stream().map(q -> q.getQuiz().getId()).toList();

        Map<Long, List<QuizOptionDto>> optionsByQuiz = new HashMap<>();
        for (ModuleQuizOptionLanguage opt : optionTranslations.findVisibleByQuizIdsAndLanguage(quizIds, languageCode)) {
            optionsByQuiz.computeIfAbsent(opt.getId().getQuizId(), ignored -> new ArrayList<>())
                    .add(new QuizOptionDto(opt.getId().getOptionId(), opt.getAnswerText(), opt.getExplanation()));
        }

        List<ModuleQuizRelatedMenu> relRows = relatedMenus.findByQuizIdsWithMenu(quizIds);
        List<ModuleMenu> sectionMenus = relRows.stream().map(ModuleQuizRelatedMenu::getMenu).toList();
        Map<Long, RelatedLessonDto> lessonsByMenuId = relatedLessonResolver.resolveByMenuId(sectionMenus, languageCode);

        Map<Long, List<RelatedLessonDto>> relatedByQuiz = new HashMap<>();
        for (ModuleQuizRelatedMenu rel : relRows) {
            RelatedLessonDto dto = lessonsByMenuId.get(rel.getId().getMenuId());
            if (dto != null) {
                relatedByQuiz.computeIfAbsent(rel.getId().getQuizId(), ignored -> new ArrayList<>()).add(dto);
            }
        }

        List<QuizQuestionDto> questions = new ArrayList<>(questionRows.size());
        for (ModuleQuizLanguage row : questionRows) {
            Long qid = row.getQuiz().getId();
            questions.add(new QuizQuestionDto(
                    qid,
                    row.getQuiz().getItemIndex(),
                    row.getQuestion(),
                    row.getQuiz().getCorrectAnswerId(),
                    optionsByQuiz.getOrDefault(qid, List.of()),
                    relatedByQuiz.getOrDefault(qid, List.of())));
        }

        return new ModuleQuizGroupDetailDto(
                module.getSlug(), languageCode, groupNo, groupLang.getGroupName(), questions);
    }
}
