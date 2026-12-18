package com.learningplatform.backend.module.practice.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ModulePracticeRelatedMenuId implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "PRACTICE_ID", nullable = false)
    private Long practiceId;

    @Column(name = "MENU_ID", nullable = false)
    private Long menuId;

    protected ModulePracticeRelatedMenuId() {
    }

    public ModulePracticeRelatedMenuId(Long practiceId, Long menuId) {
        this.practiceId = practiceId;
        this.menuId = menuId;
    }

    public Long getPracticeId() { return practiceId; }
    public Long getMenuId() { return menuId; }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ModulePracticeRelatedMenuId other)) return false;
        return Objects.equals(practiceId, other.practiceId)
                && Objects.equals(menuId, other.menuId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(practiceId, menuId);
    }
}
