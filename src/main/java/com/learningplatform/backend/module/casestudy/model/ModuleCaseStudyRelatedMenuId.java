package com.learningplatform.backend.module.casestudy.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ModuleCaseStudyRelatedMenuId implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "CASESTUDY_ID", nullable = false)
    private Long caseStudyId;

    @Column(name = "MENU_ID", nullable = false)
    private Long menuId;

    protected ModuleCaseStudyRelatedMenuId() {
    }

    public ModuleCaseStudyRelatedMenuId(Long caseStudyId, Long menuId) {
        this.caseStudyId = caseStudyId;
        this.menuId = menuId;
    }

    public Long getCaseStudyId() { return caseStudyId; }
    public Long getMenuId() { return menuId; }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ModuleCaseStudyRelatedMenuId other)) return false;
        return Objects.equals(caseStudyId, other.caseStudyId)
                && Objects.equals(menuId, other.menuId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(caseStudyId, menuId);
    }
}
