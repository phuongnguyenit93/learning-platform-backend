package com.learningplatform.backend.module.quiz.repository;

import java.util.List;

import com.learningplatform.backend.module.quiz.model.ModuleQuizRelatedMenu;
import com.learningplatform.backend.module.quiz.model.ModuleQuizRelatedMenuId;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface ModuleQuizRelatedMenuRepository
        extends Repository<ModuleQuizRelatedMenu, ModuleQuizRelatedMenuId> {

    @Query("""
            select rel from ModuleQuizRelatedMenu rel
            join fetch rel.menu section
            join fetch section.parentMenu chapter
            where rel.id.quizId in :quizIds
            order by rel.id.quizId asc, rel.sortOrder asc, rel.id.menuId asc
            """)
    List<ModuleQuizRelatedMenu> findByQuizIdsWithMenu(@Param("quizIds") List<Long> quizIds);
}
