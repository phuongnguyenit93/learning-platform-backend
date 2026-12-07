package com.learningplatform.backend.module.quiz.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ModuleQuizLanguageId implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "QUIZ_ID", nullable = false)
    private Long quizId;

    @Column(name = "LANGUAGE_CODE", nullable = false, length = 10)
    private String languageCode;

    protected ModuleQuizLanguageId() {
    }

    public ModuleQuizLanguageId(Long quizId, String languageCode) {
        this.quizId = quizId;
        this.languageCode = languageCode;
    }

    public Long getQuizId() { return quizId; }
    public String getLanguageCode() { return languageCode; }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ModuleQuizLanguageId other)) return false;
        return Objects.equals(quizId, other.quizId)
                && Objects.equals(languageCode, other.languageCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(quizId, languageCode);
    }
}
