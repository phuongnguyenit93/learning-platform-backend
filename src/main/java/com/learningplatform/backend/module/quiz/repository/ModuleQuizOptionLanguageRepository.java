package com.learningplatform.backend.module.quiz.repository;

import java.util.List;

import com.learningplatform.backend.module.quiz.model.ModuleQuizOptionLanguage;
import com.learningplatform.backend.module.quiz.model.ModuleQuizOptionLanguageId;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface ModuleQuizOptionLanguageRepository
        extends Repository<ModuleQuizOptionLanguage, ModuleQuizOptionLanguageId> {

    @Query("""
            select opt from ModuleQuizOptionLanguage opt
            join fetch opt.language l
            where opt.id.quizId in :quizIds
              and l.code = :languageCode
              and l.active = true
            order by opt.id.quizId asc, opt.id.optionId asc
            """)
    List<ModuleQuizOptionLanguage> findVisibleByQuizIdsAndLanguage(
            @Param("quizIds") List<Long> quizIds,
            @Param("languageCode") String languageCode);
}
