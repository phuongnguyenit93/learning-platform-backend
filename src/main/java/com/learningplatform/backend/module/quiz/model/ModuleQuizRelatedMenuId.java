package com.learningplatform.backend.module.quiz.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ModuleQuizRelatedMenuId implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "QUIZ_ID", nullable = false)
    private Long quizId;

    @Column(name = "MENU_ID", nullable = false)
    private Long menuId;

    protected ModuleQuizRelatedMenuId() {
    }

    public ModuleQuizRelatedMenuId(Long quizId, Long menuId) {
        this.quizId = quizId;
        this.menuId = menuId;
    }

    public Long getQuizId() { return quizId; }
    public Long getMenuId() { return menuId; }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ModuleQuizRelatedMenuId other)) return false;
        return Objects.equals(quizId, other.quizId)
                && Objects.equals(menuId, other.menuId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(quizId, menuId);
    }
}
