package com.learningplatform.backend.module.quiz.repository;

import java.util.List;

import com.learningplatform.backend.module.quiz.model.ModuleQuizLanguage;
import com.learningplatform.backend.module.quiz.model.ModuleQuizLanguageId;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface ModuleQuizLanguageRepository
        extends Repository<ModuleQuizLanguage, ModuleQuizLanguageId> {

    @Query("""
            select ql from ModuleQuizLanguage ql
            join fetch ql.quiz q
            join fetch ql.language l
            where q.group.id = :groupId
              and q.active = true
              and l.code = :languageCode
              and l.active = true
            order by q.sortOrder asc, q.itemIndex asc, q.id asc
            """)
    List<ModuleQuizLanguage> findVisibleByGroupAndLanguage(
            @Param("groupId") Long groupId,
            @Param("languageCode") String languageCode);
}
