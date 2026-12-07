package com.learningplatform.backend.module.interview.repository;

import java.util.List;
import java.util.Optional;

import com.learningplatform.backend.module.interview.model.ModuleInterviewGroupLanguage;
import com.learningplatform.backend.module.interview.model.ModuleInterviewGroupLanguageId;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface ModuleInterviewGroupLanguageRepository
        extends Repository<ModuleInterviewGroupLanguage, ModuleInterviewGroupLanguageId> {

    @Query("""
            select gl from ModuleInterviewGroupLanguage gl
            join fetch gl.group g
            join fetch gl.language l
            where g.module.id = :moduleId
              and g.active = true
              and l.code = :languageCode
              and l.active = true
            order by g.sortOrder asc, g.groupNo asc, g.id asc
            """)
    List<ModuleInterviewGroupLanguage> findVisibleByModuleAndLanguage(
            @Param("moduleId") Long moduleId,
            @Param("languageCode") String languageCode);

    @Query("""
            select gl from ModuleInterviewGroupLanguage gl
            join fetch gl.group g
            join fetch gl.language l
            where g.module.id = :moduleId
              and g.groupNo = :groupNo
              and g.active = true
              and l.code = :languageCode
              and l.active = true
            """)
    Optional<ModuleInterviewGroupLanguage> findVisibleByModuleAndGroupNoAndLanguage(
            @Param("moduleId") Long moduleId,
            @Param("groupNo") Integer groupNo,
            @Param("languageCode") String languageCode);

    @Query("""
            select i.group.id, count(il.id.interviewId)
            from ModuleInterviewLanguage il
            join il.interview i
            join il.language l
            where i.group.module.id = :moduleId
              and i.group.active = true
              and i.active = true
              and l.code = :languageCode
              and l.active = true
            group by i.group.id
            """)
    List<Object[]> countVisibleQuestionsByGroup(
            @Param("moduleId") Long moduleId,
            @Param("languageCode") String languageCode);
}
