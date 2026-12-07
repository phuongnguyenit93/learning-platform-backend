package com.learningplatform.backend.module.interview.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ModuleInterviewLanguageId implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "INTERVIEW_ID", nullable = false)
    private Long interviewId;

    @Column(name = "LANGUAGE_CODE", nullable = false, length = 10)
    private String languageCode;

    protected ModuleInterviewLanguageId() {
    }

    public ModuleInterviewLanguageId(Long interviewId, String languageCode) {
        this.interviewId = interviewId;
        this.languageCode = languageCode;
    }

    public Long getInterviewId() { return interviewId; }
    public String getLanguageCode() { return languageCode; }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ModuleInterviewLanguageId other)) return false;
        return Objects.equals(interviewId, other.interviewId)
                && Objects.equals(languageCode, other.languageCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(interviewId, languageCode);
    }
}
