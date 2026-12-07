package com.learningplatform.backend.module.quiz.repository;

import java.util.List;
import java.util.Optional;

import com.learningplatform.backend.module.quiz.model.ModuleQuizGroupLanguage;
import com.learningplatform.backend.module.quiz.model.ModuleQuizGroupLanguageId;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface ModuleQuizGroupLanguageRepository
        extends Repository<ModuleQuizGroupLanguage, ModuleQuizGroupLanguageId> {

    @Query("""
            select gl from ModuleQuizGroupLanguage gl
            join fetch gl.group g
            join fetch gl.language l
            where g.module.id = :moduleId
              and g.active = true
              and l.code = :languageCode
              and l.active = true
            order by g.sortOrder asc, g.groupNo asc, g.id asc
            """)
    List<ModuleQuizGroupLanguage> findVisibleByModuleAndLanguage(
            @Param("moduleId") Long moduleId,
            @Param("languageCode") String languageCode);

    @Query("""
            select gl from ModuleQuizGroupLanguage gl
            join fetch gl.group g
            join fetch gl.language l
            where g.module.id = :moduleId
              and g.groupNo = :groupNo
              and g.active = true
              and l.code = :languageCode
              and l.active = true
            """)
    Optional<ModuleQuizGroupLanguage> findVisibleByModuleAndGroupNoAndLanguage(
            @Param("moduleId") Long moduleId,
            @Param("groupNo") Integer groupNo,
            @Param("languageCode") String languageCode);

    @Query("""
            select q.group.id, count(ql.id.quizId)
            from ModuleQuizLanguage ql
            join ql.quiz q
            join ql.language l
            where q.group.module.id = :moduleId
              and q.group.active = true
              and q.active = true
              and l.code = :languageCode
              and l.active = true
            group by q.group.id
            """)
    List<Object[]> countVisibleQuestionsByGroup(
            @Param("moduleId") Long moduleId,
            @Param("languageCode") String languageCode);
}
