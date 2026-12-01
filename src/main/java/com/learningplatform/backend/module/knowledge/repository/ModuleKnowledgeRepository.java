package com.learningplatform.backend.module.knowledge.repository;

import java.util.List;
import java.util.Optional;

import com.learningplatform.backend.module.knowledge.model.ModuleKnowledge;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/** Read-only language-independent Knowledge metadata attached to a Section. */
public interface ModuleKnowledgeRepository extends Repository<ModuleKnowledge, Long> {

    Optional<ModuleKnowledge> findByMenuIdAndActiveTrue(Long menuId);

    Optional<ModuleKnowledge> findByIdAndActiveTrue(Long id);

    /**
     * Read-only scalar projection for public lesson availability.
     * A WRITTEN lesson needs nonblank Markdown and valid difficulty, not QA
     * metadata. The summary flag is independent of publication readiness.
     * Bind the regex as a parameter so backslashes are not interpreted by
     * MySQL SQL string-literal parsing. Oracle and H2 receive the same pattern.
     */
    @Query(value = """
            select menu.ID as menuId, knowledge.ID as knowledgeId,
                   knowledge.DIFFICULT as difficulty,
                   case when knowledge.DIFFICULT is not null
                         and translation.STATUS = 'WRITTEN'
                         and REGEXP_LIKE(translation.CONTENT, :nonWhitespacePattern)
                        then 1 else 0 end as available,
                   case when REGEXP_LIKE(translation.SUMMARY, :nonWhitespacePattern)
                        then 1 else 0 end as hasSummary
            from MODULE_MENU menu
            left join MODULE_KNOWLEDGE knowledge
                   on knowledge.MENU_ID = menu.ID
                  and knowledge.IS_ACTIVE = 1
            left join MODULE_KNOWLEDGE_LANGUAGE translation
                   on translation.KNOWLEDGE_ID = knowledge.ID
                  and translation.LANGUAGE_CODE = :languageCode
            where menu.ID in (:sectionIds)
              and menu.NODE_TYPE = 'SECTION'
              and menu.IS_ACTIVE = 1
            """, nativeQuery = true)
    List<KnowledgeAvailability> findAvailabilityBySectionIdsAndLanguageWithPattern(
            @Param("sectionIds") List<Long> sectionIds,
            @Param("languageCode") String languageCode,
            @Param("nonWhitespacePattern") String nonWhitespacePattern);

    default List<KnowledgeAvailability> findAvailabilityBySectionIdsAndLanguage(
            List<Long> sectionIds, String languageCode) {
        return findAvailabilityBySectionIdsAndLanguageWithPattern(sectionIds, languageCode, "\\S");
    }

    interface KnowledgeAvailability {
        Long getMenuId();
        Long getKnowledgeId();
        String getDifficulty();
        Integer getAvailable();
        Integer getHasSummary();
    }
}
