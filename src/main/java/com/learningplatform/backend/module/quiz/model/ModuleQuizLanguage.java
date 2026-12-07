package com.learningplatform.backend.module.quiz.model;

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

@Entity
@Immutable
@Table(name = "MODULE_QUIZ_LANGUAGE",
        indexes = @Index(name = "IX_MQL_LANGUAGE", columnList = "LANGUAGE_CODE"))
public class ModuleQuizLanguage {

    @EmbeddedId
    private ModuleQuizLanguageId id;

    @MapsId("quizId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "QUIZ_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_MQL_QUIZ"))
    private ModuleQuiz quiz;

    @MapsId("languageCode")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "LANGUAGE_CODE", nullable = false, foreignKey = @ForeignKey(name = "FK_MQL_LANGUAGE"))
    private Language language;

    @Lob
    @Column(name = "QUESTION", nullable = false)
    private String question;

    protected ModuleQuizLanguage() {
    }

    public ModuleQuizLanguageId getId() { return id; }
    public ModuleQuiz getQuiz() { return quiz; }
    public Language getLanguage() { return language; }
    public String getQuestion() { return question; }
}
