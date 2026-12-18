package com.learningplatform.backend.module.practice.repository;

import java.util.List;

import com.learningplatform.backend.module.practice.model.ModulePracticeRelatedMenu;
import com.learningplatform.backend.module.practice.model.ModulePracticeRelatedMenuId;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/** Read-only related CHAPTER/SECTION menu mappings for module practice briefs. */
public interface ModulePracticeRelatedMenuRepository
        extends Repository<ModulePracticeRelatedMenu, ModulePracticeRelatedMenuId> {

    @Query("""
            select relation from ModulePracticeRelatedMenu relation
            join fetch relation.menu menu
            left join fetch menu.parentMenu parentMenu
            where relation.practice.id in :practiceIds
            order by relation.practice.id, relation.sortOrder, menu.id
            """)
    List<ModulePracticeRelatedMenu> findByPracticeIds(@Param("practiceIds") List<Long> practiceIds);
}
