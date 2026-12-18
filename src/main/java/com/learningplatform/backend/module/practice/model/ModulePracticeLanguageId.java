package com.learningplatform.backend.module.practice.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ModulePracticeLanguageId implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "PRACTICE_ID", nullable = false)
    private Long practiceId;

    @Column(name = "LANGUAGE_CODE", nullable = false, length = 10)
    private String languageCode;

    protected ModulePracticeLanguageId() {
    }

    public ModulePracticeLanguageId(Long practiceId, String languageCode) {
        this.practiceId = practiceId;
        this.languageCode = languageCode;
    }

    public Long getPracticeId() { return practiceId; }
    public String getLanguageCode() { return languageCode; }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ModulePracticeLanguageId other)) return false;
        return Objects.equals(practiceId, other.practiceId)
                && Objects.equals(languageCode, other.languageCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(practiceId, languageCode);
    }
}
