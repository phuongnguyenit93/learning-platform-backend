package com.learningplatform.backend.module.casestudy.model;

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
@Table(name = "MODULE_CASESTUDY_LANGUAGE",
        indexes = @Index(name = "IX_MCL_LANGUAGE", columnList = "LANGUAGE_CODE"))
public class ModuleCaseStudyLanguage {

    @EmbeddedId
    private ModuleCaseStudyLanguageId id;

    @MapsId("caseStudyId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CASESTUDY_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_MCL_CASESTUDY"))
    private ModuleCaseStudy caseStudy;

    @MapsId("languageCode")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "LANGUAGE_CODE", nullable = false, foreignKey = @ForeignKey(name = "FK_MCL_LANGUAGE"))
    private Language language;

    @Lob
    @Column(name = "SITUATION", nullable = false)
    private String situation;

    @Lob
    @Column(name = "RESOLVE", nullable = false)
    private String resolve;

    @Lob
    @Column(name = "KNOWLEDGE", nullable = false)
    private String knowledge;

    @Lob
    @Column(name = "ANSWER", nullable = false)
    private String answer;

    protected ModuleCaseStudyLanguage() {
    }

    public ModuleCaseStudyLanguageId getId() { return id; }
    public ModuleCaseStudy getCaseStudy() { return caseStudy; }
    public Language getLanguage() { return language; }
    public String getSituation() { return situation; }
    public String getResolve() { return resolve; }
    public String getKnowledge() { return knowledge; }
    public String getAnswer() { return answer; }
}
