package com.learningplatform.backend.module.interview.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ModuleInterviewGroupLanguageId implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "GROUP_ID", nullable = false)
    private Long groupId;

    @Column(name = "LANGUAGE_CODE", nullable = false, length = 10)
    private String languageCode;

    protected ModuleInterviewGroupLanguageId() {
    }

    public ModuleInterviewGroupLanguageId(Long groupId, String languageCode) {
        this.groupId = groupId;
        this.languageCode = languageCode;
    }

    public Long getGroupId() { return groupId; }
    public String getLanguageCode() { return languageCode; }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof ModuleInterviewGroupLanguageId other)) return false;
        return Objects.equals(groupId, other.groupId)
                && Objects.equals(languageCode, other.languageCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupId, languageCode);
    }
}
