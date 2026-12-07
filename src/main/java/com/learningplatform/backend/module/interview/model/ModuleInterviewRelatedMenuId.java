package com.learningplatform.backend.module.interview.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ModuleInterviewRelatedMenuId implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "INTERVIEW_ID", nullable = false)
    private Long interviewId;

    @Column(name = "MENU_ID", nullable = false)
    private Long menuId;

    protected ModuleInterviewRelatedMenuId() {
    }

    public ModuleInterviewRelatedMenuId(Long interviewId, Long menuId) {
        this.interviewId = interviewId;
        this.menuId = menuId;
    }

    public Long getInterviewId() { return interviewId; }
    public Long getMenuId() { return menuId; }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ModuleInterviewRelatedMenuId other)) return false;
        return Objects.equals(interviewId, other.interviewId)
                && Objects.equals(menuId, other.menuId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(interviewId, menuId);
    }
}
