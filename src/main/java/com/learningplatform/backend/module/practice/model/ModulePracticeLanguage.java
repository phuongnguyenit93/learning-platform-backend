package com.learningplatform.backend.module.practice.model;

import com.learningplatform.backend.shared.language.model.Language;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

/** Localized title and Markdown brief of one module practice scenario. */
@Entity
@Immutable
@Table(name = "MODULE_PRACTICE_LANGUAGE",
        indexes = @Index(name = "IX_MPL_LANGUAGE", columnList = "LANGUAGE_CODE"))
public class ModulePracticeLanguage {

    @EmbeddedId
    private ModulePracticeLanguageId id;

    @MapsId("practiceId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "PRACTICE_ID", nullable = false,
            foreignKey = @ForeignKey(name = "FK_MPL_PRACTICE"))
    private ModulePractice practice;

    @MapsId("languageCode")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "LANGUAGE_CODE", nullable = false,
            foreignKey = @ForeignKey(name = "FK_MPL_LANGUAGE"))
    private Language language;

    @Column(name = "TITLE", nullable = false, length = 300)
    private String title;

    @Lob
    @Column(name = "CONTENT", nullable = false)
    private String content;

    protected ModulePracticeLanguage() {
    }

    public ModulePracticeLanguageId getId() { return id; }
    public ModulePractice getPractice() { return practice; }
    public Language getLanguage() { return language; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
}
