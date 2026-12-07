package com.learningplatform.backend.module.interview.repository;

import java.util.List;

import com.learningplatform.backend.module.interview.model.ModuleInterviewLanguage;
import com.learningplatform.backend.module.interview.model.ModuleInterviewLanguageId;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface ModuleInterviewLanguageRepository
        extends Repository<ModuleInterviewLanguage, ModuleInterviewLanguageId> {

    @Query("""
            select il from ModuleInterviewLanguage il
            join fetch il.interview i
            join fetch il.language l
            where i.group.id = :groupId
              and i.active = true
              and l.code = :languageCode
              and l.active = true
            order by i.sortOrder asc, i.itemIndex asc, i.id asc
            """)
    List<ModuleInterviewLanguage> findVisibleByGroupAndLanguage(
            @Param("groupId") Long groupId,
            @Param("languageCode") String languageCode);
}
