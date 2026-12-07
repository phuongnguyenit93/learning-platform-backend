package com.learningplatform.backend.module.casestudy.repository;

import java.util.List;
import java.util.Optional;

import com.learningplatform.backend.module.casestudy.model.ModuleCaseStudyGroupLanguage;
import com.learningplatform.backend.module.casestudy.model.ModuleCaseStudyGroupLanguageId;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface ModuleCaseStudyGroupLanguageRepository
        extends Repository<ModuleCaseStudyGroupLanguage, ModuleCaseStudyGroupLanguageId> {

    @Query("""
            select gl from ModuleCaseStudyGroupLanguage gl
            join fetch gl.group g
            join fetch gl.language l
            where g.module.id = :moduleId
              and g.active = true
              and l.code = :languageCode
              and l.active = true
            order by g.sortOrder asc, g.groupNo asc, g.id asc
            """)
    List<ModuleCaseStudyGroupLanguage> findVisibleByModuleAndLanguage(
            @Param("moduleId") Long moduleId,
            @Param("languageCode") String languageCode);

    @Query("""
            select gl from ModuleCaseStudyGroupLanguage gl
            join fetch gl.group g
            join fetch gl.language l
            where g.module.id = :moduleId
              and g.groupNo = :groupNo
              and g.active = true
              and l.code = :languageCode
              and l.active = true
            """)
    Optional<ModuleCaseStudyGroupLanguage> findVisibleByModuleAndGroupNoAndLanguage(
            @Param("moduleId") Long moduleId,
            @Param("groupNo") Integer groupNo,
            @Param("languageCode") String languageCode);

    @Query("""
            select c.group.id, count(cl.id.caseStudyId)
            from ModuleCaseStudyLanguage cl
            join cl.caseStudy c
            join cl.language l
            where c.group.module.id = :moduleId
              and c.group.active = true
              and c.active = true
              and l.code = :languageCode
              and l.active = true
            group by c.group.id
            """)
    List<Object[]> countVisibleCasesByGroup(
            @Param("moduleId") Long moduleId,
            @Param("languageCode") String languageCode);
}
