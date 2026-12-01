package com.learningplatform.backend.topic.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.learningplatform.backend.module.core.service.ModuleApiRequestValidator;
import com.learningplatform.backend.shared.language.repository.LanguageRepository;
import com.learningplatform.backend.topic.dto.TopicKnowledgeCountsDto;
import com.learningplatform.backend.topic.dto.TopicStructureNodeDto;
import com.learningplatform.backend.topic.dto.TopicStructureNodeKind;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * One aggregate query per language/Topic (not one menu request per Module).
 * Counts the same localized and published lessons the Module Menu exposes,
 * without transferring any Markdown CLOB to the application.
 */
@Service
@Profile({"oracle", "mysql"})
@Transactional(readOnly = true)
public class TopicKnowledgeCountsService {

    private static final int IN_BATCH_SIZE = 800; // Oracle IN-list limit = 1000

    private static final String COUNTS_SQL = """
            SELECT m.SLUG AS MODULE_SLUG, COUNT(DISTINCT k.ID) AS LESSON_COUNT
            FROM MODULE m
            JOIN MODULE_MENU chapter
                 ON chapter.MODULE_ID = m.ID
                AND chapter.NODE_TYPE = 'CHAPTER' AND chapter.IS_ACTIVE = 1
            JOIN MODULE_MENU_LANGUAGE chapterTitle
                 ON chapterTitle.MENU_ID = chapter.ID AND chapterTitle.LANGUAGE_CODE = ?
            JOIN MODULE_MENU section
                 ON section.MENU_PARENT_ID = chapter.ID
                AND section.NODE_TYPE = 'SECTION' AND section.IS_ACTIVE = 1
            JOIN MODULE_MENU_LANGUAGE sectionTitle
                 ON sectionTitle.MENU_ID = section.ID AND sectionTitle.LANGUAGE_CODE = ?
            JOIN MODULE_KNOWLEDGE k
                 ON k.MENU_ID = section.ID AND k.IS_ACTIVE = 1 AND k.DIFFICULT IS NOT NULL
            JOIN MODULE_KNOWLEDGE_LANGUAGE tr
                 ON tr.KNOWLEDGE_ID = k.ID AND tr.LANGUAGE_CODE = ?
                AND tr.STATUS = 'WRITTEN' AND REGEXP_LIKE(tr.CONTENT, ?)
            WHERE m.IS_ACTIVE = 1 AND m.SLUG IN (%s)
            GROUP BY m.SLUG
            """;

    private final TopicStructureService structures;
    private final LanguageRepository languages;
    private final JdbcTemplate jdbc;

    public TopicKnowledgeCountsService(
            TopicStructureService structures, LanguageRepository languages, JdbcTemplate jdbc) {
        this.structures = structures;
        this.languages = languages;
        this.jdbc = jdbc;
    }

    public TopicKnowledgeCountsDto getCounts(Long topicId, String languageCode) {
        ModuleApiRequestValidator.validateLanguageCode(languageCode);
        // Validate Topic visibility and only return Module slugs exposed by its public tree.
        var structure = structures.getStructure(topicId);
        if (languages.findByCodeAndActiveTrue(languageCode).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Language not available");
        }
        Map<String, Long> counts = new LinkedHashMap<>();
        collectModules(structure.root(), counts);
        List<String> slugs = new ArrayList<>(counts.keySet());

        for (int start = 0; start < slugs.size(); start += IN_BATCH_SIZE) {
            List<String> batch = slugs.subList(start, Math.min(start + IN_BATCH_SIZE, slugs.size()));
            String placeholders = String.join(",", Collections.nCopies(batch.size(), "?"));
            List<Object> bindings = new ArrayList<>();
            bindings.add(languageCode);
            bindings.add(languageCode);
            bindings.add(languageCode);
            // PreparedStatement avoids different SQL backslash escaping in MySQL.
            bindings.add("\\S");
            bindings.addAll(batch);
            jdbc.query(COUNTS_SQL.formatted(placeholders), rs -> {
                counts.put(rs.getString("MODULE_SLUG"), rs.getLong("LESSON_COUNT"));
            }, bindings.toArray());
        }
        return new TopicKnowledgeCountsDto(languageCode, counts);
    }

    private static void collectModules(TopicStructureNodeDto node, Map<String, Long> counts) {
        if (node.kind() == TopicStructureNodeKind.MODULE) {
            counts.put(node.slug(), 0L);
        }
        for (TopicStructureNodeDto child : node.children()) {
            collectModules(child, counts);
        }
    }
}
