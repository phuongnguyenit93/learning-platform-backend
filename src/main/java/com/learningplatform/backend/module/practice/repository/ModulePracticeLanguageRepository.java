package com.learningplatform.backend.module.practice.repository;

import java.util.List;
import java.util.Optional;

import com.learningplatform.backend.module.practice.model.ModulePracticeLanguage;
import com.learningplatform.backend.module.practice.model.ModulePracticeLanguageId;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/** Read-only localized practice content. */
public interface ModulePracticeLanguageRepository
        extends Repository<ModulePracticeLanguage, ModulePracticeLanguageId> {

    @Query("""
            select translation from ModulePracticeLanguage translation
            join fetch translation.practice practice
            join fetch translation.language language
            where practice.module.id = :moduleId
              and practice.active = true
              and language.code = :languageCode
              and language.active = true
            order by practice.sortOrder, practice.id
            """)
    List<ModulePracticeLanguage> findVisibleByModuleAndLanguage(
            @Param("moduleId") Long moduleId,
            @Param("languageCode") String languageCode);

    @Query("""
            select translation from ModulePracticeLanguage translation
            join fetch translation.practice practice
            join fetch translation.language language
            where practice.module.id = :moduleId
              and practice.practiceKey = :practiceKey
              and practice.active = true
              and language.code = :languageCode
              and language.active = true
            """)
    Optional<ModulePracticeLanguage> findVisibleByModuleAndKeyAndLanguage(
            @Param("moduleId") Long moduleId,
            @Param("practiceKey") String practiceKey,
            @Param("languageCode") String languageCode);
}
