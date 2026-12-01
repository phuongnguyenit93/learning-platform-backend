package com.learningplatform.backend.topic.service;

import java.util.List;

import com.learningplatform.backend.topic.dto.TopicModuleProgressDto;
import com.learningplatform.backend.topic.dto.TopicModuleProgressPublicDto;
import com.learningplatform.backend.topic.model.IncompleteModuleStatus;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read-only module readiness based on the primary Vietnamese Markdown.
 * One aggregate SQL for every Topic; incomplete SERVICE_NAME lists are only
 * queried when the admin opens their details. Nothing loads Markdown into Java.
 */
@Service
@Profile({"oracle", "mysql"})
@Transactional(readOnly = true)
public class TopicModuleProgressService {

    private final JdbcTemplate jdbc;

    public TopicModuleProgressService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Also supports Module placements directly under Topic and inside Groups.
    // LENGTH(CLOB) avoids scanning the CLOB with REGEXP_LIKE and is portable to
    // H2 integration tests; imports are responsible for trimming blank content.
    private static final String PROGRESS_CTE = """
            WITH placed AS (
                SELECT COALESCE(p.TOPIC_ID, g.TOPIC_ID) AS TOPIC_ID,
                       m.ID AS MODULE_ID, m.SERVICE_NAME
                FROM TOPIC_GROUP_MODULE p
                JOIN MODULE m ON m.ID = p.MODULE_ID AND m.IS_ACTIVE = 1
                LEFT JOIN TOPIC_GROUP g ON g.ID = p.GROUP_ID
                WHERE p.IS_ACTIVE = 1
                  AND (p.GROUP_ID IS NULL OR g.IS_ACTIVE = 1)
            ), progress AS (
                SELECT p.TOPIC_ID, p.MODULE_ID, p.SERVICE_NAME,
                       COUNT(DISTINCT chapter.ID) AS CHAPTER_COUNT,
                       COUNT(section.ID) AS SECTION_COUNT,
                       SUM(CASE WHEN section.ID IS NOT NULL
                                      AND k.DIFFICULT IS NOT NULL
                                      AND tr.STATUS = 'WRITTEN'
                                      AND LENGTH(tr.CONTENT) > 0
                                THEN 1 ELSE 0 END) AS WRITTEN_COUNT
                FROM placed p
                LEFT JOIN MODULE_MENU chapter
                       ON chapter.MODULE_ID = p.MODULE_ID
                      AND chapter.NODE_TYPE = 'CHAPTER' AND chapter.IS_ACTIVE = 1
                LEFT JOIN MODULE_MENU section
                       ON section.MENU_PARENT_ID = chapter.ID
                      AND section.NODE_TYPE = 'SECTION' AND section.IS_ACTIVE = 1
                LEFT JOIN MODULE_KNOWLEDGE k
                       ON k.MENU_ID = section.ID AND k.IS_ACTIVE = 1
                LEFT JOIN MODULE_KNOWLEDGE_LANGUAGE tr
                       ON tr.KNOWLEDGE_ID = k.ID AND tr.LANGUAGE_CODE = 'vi'
                GROUP BY p.TOPIC_ID, p.MODULE_ID, p.SERVICE_NAME
            )
            """;

    private static final String ALL_TOPICS_SQL = PROGRESS_CTE + """
            SELECT t.ID AS TOPIC_ID,
                   COUNT(progress.MODULE_ID) AS TOTAL_MODULES,
                   SUM(CASE WHEN progress.CHAPTER_COUNT > 0
                                 AND progress.SECTION_COUNT > 0
                                 AND progress.WRITTEN_COUNT = progress.SECTION_COUNT
                            THEN 1 ELSE 0 END) AS COMPLETED_MODULES,
                   SUM(CASE WHEN progress.CHAPTER_COUNT > 0
                                 AND (progress.SECTION_COUNT = 0
                                      OR progress.WRITTEN_COUNT < progress.SECTION_COUNT)
                            THEN 1 ELSE 0 END) AS PARTIAL_MODULES,
                   SUM(CASE WHEN progress.MODULE_ID IS NOT NULL
                                 AND progress.CHAPTER_COUNT = 0
                            THEN 1 ELSE 0 END) AS NOT_STARTED_MODULES
            FROM TOPIC t
            LEFT JOIN progress ON progress.TOPIC_ID = t.ID
            WHERE (? = 1 OR (t.STATUS <> 'HIDDEN'
                AND EXISTS (SELECT 1 FROM CATEGORY category
                            WHERE category.ID = t.CATEGORY_ID AND category.IS_ACTIVE = 1)))
            GROUP BY t.ID
            ORDER BY t.ID
            """;

    private static final String INCOMPLETE_DETAILS_SQL = PROGRESS_CTE + """
            SELECT SERVICE_NAME
            FROM progress
            WHERE TOPIC_ID = ?
              AND ((? = 'PARTIAL' AND CHAPTER_COUNT > 0
                    AND (SECTION_COUNT = 0 OR WRITTEN_COUNT < SECTION_COUNT))
                OR (? = 'NOT_STARTED' AND CHAPTER_COUNT = 0))
            ORDER BY SERVICE_NAME
            """;

    public List<TopicModuleProgressDto> getAllForAdmin() {
        return jdbc.query(ALL_TOPICS_SQL, (rs, row) -> new TopicModuleProgressDto(
                rs.getLong("TOPIC_ID"), rs.getLong("TOTAL_MODULES"),
                rs.getLong("COMPLETED_MODULES"), rs.getLong("PARTIAL_MODULES"),
                rs.getLong("NOT_STARTED_MODULES")), 1);
    }

    public List<TopicModuleProgressPublicDto> getPublicSummary() {
        return jdbc.query(ALL_TOPICS_SQL, (rs, row) -> new TopicModuleProgressPublicDto(
                rs.getLong("TOPIC_ID"), rs.getLong("TOTAL_MODULES"),
                rs.getLong("COMPLETED_MODULES")), 0);
    }

    public List<String> getIncompleteServiceNames(Long topicId, IncompleteModuleStatus status) {
        return jdbc.queryForList(INCOMPLETE_DETAILS_SQL, String.class,
                topicId, status.name(), status.name());
    }
}
