package com.learningplatform.backend.module.casestudy.repository;

import java.util.List;

import com.learningplatform.backend.module.casestudy.model.ModuleCaseStudyLanguage;
import com.learningplatform.backend.module.casestudy.model.ModuleCaseStudyLanguageId;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface ModuleCaseStudyLanguageRepository
        extends Repository<ModuleCaseStudyLanguage, ModuleCaseStudyLanguageId> {

    @Query("""
            select cl from ModuleCaseStudyLanguage cl
            join fetch cl.caseStudy c
            join fetch cl.language l
            where c.group.id = :groupId
              and c.active = true
              and l.code = :languageCode
              and l.active = true
            order by c.sortOrder asc, c.itemIndex asc, c.id asc
            """)
    List<ModuleCaseStudyLanguage> findVisibleByGroupAndLanguage(
            @Param("groupId") Long groupId,
            @Param("languageCode") String languageCode);
}
