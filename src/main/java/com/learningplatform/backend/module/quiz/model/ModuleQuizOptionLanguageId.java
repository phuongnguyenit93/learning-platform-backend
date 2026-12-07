package com.learningplatform.backend.module.quiz.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ModuleQuizOptionLanguageId implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "QUIZ_ID", nullable = false)
    private Long quizId;

    @Column(name = "OPTION_ID", nullable = false, length = 1)
    private String optionId;

    @Column(name = "LANGUAGE_CODE", nullable = false, length = 10)
    private String languageCode;

    protected ModuleQuizOptionLanguageId() {
    }

    public ModuleQuizOptionLanguageId(Long quizId, String optionId, String languageCode) {
        this.quizId = quizId;
        this.optionId = optionId;
        this.languageCode = languageCode;
    }

    public Long getQuizId() { return quizId; }
    public String getOptionId() { return optionId; }
    public String getLanguageCode() { return languageCode; }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ModuleQuizOptionLanguageId other)) return false;
        return Objects.equals(quizId, other.quizId)
                && Objects.equals(optionId, other.optionId)
                && Objects.equals(languageCode, other.languageCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(quizId, optionId, languageCode);
    }
}
