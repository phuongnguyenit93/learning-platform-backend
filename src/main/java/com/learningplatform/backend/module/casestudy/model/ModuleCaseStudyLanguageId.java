package com.learningplatform.backend.module.casestudy.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ModuleCaseStudyLanguageId implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "CASESTUDY_ID", nullable = false)
    private Long caseStudyId;

    @Column(name = "LANGUAGE_CODE", nullable = false, length = 10)
    private String languageCode;

    protected ModuleCaseStudyLanguageId() {
    }

    public ModuleCaseStudyLanguageId(Long caseStudyId, String languageCode) {
        this.caseStudyId = caseStudyId;
        this.languageCode = languageCode;
    }

    public Long getCaseStudyId() { return caseStudyId; }
    public String getLanguageCode() { return languageCode; }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ModuleCaseStudyLanguageId other)) return false;
        return Objects.equals(caseStudyId, other.caseStudyId)
                && Objects.equals(languageCode, other.languageCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(caseStudyId, languageCode);
    }
}
