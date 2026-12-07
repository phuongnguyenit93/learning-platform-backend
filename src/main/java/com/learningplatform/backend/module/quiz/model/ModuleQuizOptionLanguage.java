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
import org.hibernate.annotations.Check;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Check(constraints = "OPTION_ID IN ('A', 'B', 'C', 'D')")
@Table(name = "MODULE_QUIZ_OPTION_LANGUAGE",
        indexes = @Index(name = "IX_MQOL_LANGUAGE", columnList = "LANGUAGE_CODE"))
public class ModuleQuizOptionLanguage {

    @EmbeddedId
    private ModuleQuizOptionLanguageId id;

    @MapsId("quizId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "QUIZ_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_MQOL_QUIZ"))
    private ModuleQuiz quiz;

    @MapsId("languageCode")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "LANGUAGE_CODE", nullable = false, foreignKey = @ForeignKey(name = "FK_MQOL_LANGUAGE"))
    private Language language;

    @Lob
    @Column(name = "ANSWER_TEXT", nullable = false)
    private String answerText;

    @Lob
    @Column(name = "EXPLANATION", nullable = false)
    private String explanation;

    protected ModuleQuizOptionLanguage() {
    }

    public ModuleQuizOptionLanguageId getId() { return id; }
    public ModuleQuiz getQuiz() { return quiz; }
    public Language getLanguage() { return language; }
    public String getAnswerText() { return answerText; }
    public String getExplanation() { return explanation; }
}
