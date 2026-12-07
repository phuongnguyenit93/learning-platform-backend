package com.learningplatform.backend.module.casestudy.repository;

import java.util.List;

import com.learningplatform.backend.module.casestudy.model.ModuleCaseStudyRelatedMenu;
import com.learningplatform.backend.module.casestudy.model.ModuleCaseStudyRelatedMenuId;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface ModuleCaseStudyRelatedMenuRepository
        extends Repository<ModuleCaseStudyRelatedMenu, ModuleCaseStudyRelatedMenuId> {

    @Query("""
            select rel from ModuleCaseStudyRelatedMenu rel
            join fetch rel.menu section
            join fetch section.parentMenu chapter
            where rel.id.caseStudyId in :caseStudyIds
            order by rel.id.caseStudyId asc, rel.sortOrder asc, rel.id.menuId asc
            """)
    List<ModuleCaseStudyRelatedMenu> findByCaseStudyIdsWithMenu(@Param("caseStudyIds") List<Long> caseStudyIds);
}
