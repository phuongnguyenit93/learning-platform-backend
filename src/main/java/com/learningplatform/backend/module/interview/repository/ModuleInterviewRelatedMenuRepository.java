package com.learningplatform.backend.module.interview.repository;

import java.util.List;

import com.learningplatform.backend.module.interview.model.ModuleInterviewRelatedMenu;
import com.learningplatform.backend.module.interview.model.ModuleInterviewRelatedMenuId;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface ModuleInterviewRelatedMenuRepository
        extends Repository<ModuleInterviewRelatedMenu, ModuleInterviewRelatedMenuId> {

    @Query("""
            select rel from ModuleInterviewRelatedMenu rel
            join fetch rel.menu section
            join fetch section.parentMenu chapter
            where rel.id.interviewId in :interviewIds
            order by rel.id.interviewId asc, rel.sortOrder asc, rel.id.menuId asc
            """)
    List<ModuleInterviewRelatedMenu> findByInterviewIdsWithMenu(@Param("interviewIds") List<Long> interviewIds);
}
