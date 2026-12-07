package com.learningplatform.backend.module.interview.model;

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
@Table(name = "MODULE_INTERVIEW_LANGUAGE",
        indexes = @Index(name = "IX_MIL_LANGUAGE", columnList = "LANGUAGE_CODE"))
public class ModuleInterviewLanguage {

    @EmbeddedId
    private ModuleInterviewLanguageId id;

    @MapsId("interviewId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "INTERVIEW_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_MIL_INTERVIEW"))
    private ModuleInterview interview;

    @MapsId("languageCode")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "LANGUAGE_CODE", nullable = false, foreignKey = @ForeignKey(name = "FK_MIL_LANGUAGE"))
    private Language language;

    @Lob
    @Column(name = "QUESTION", nullable = false)
    private String question;

    @Lob
    @Column(name = "KNOWLEDGE")
    private String knowledge;

    @Lob
    @Column(name = "ANSWER", nullable = false)
    private String answer;

    protected ModuleInterviewLanguage() {
    }

    public ModuleInterviewLanguageId getId() { return id; }
    public ModuleInterview getInterview() { return interview; }
    public Language getLanguage() { return language; }
    public String getQuestion() { return question; }
    public String getKnowledge() { return knowledge; }
    public String getAnswer() { return answer; }
}
