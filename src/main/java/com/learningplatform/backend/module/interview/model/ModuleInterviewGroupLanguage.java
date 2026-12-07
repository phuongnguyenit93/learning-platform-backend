package com.learningplatform.backend.module.interview.model;

import com.learningplatform.backend.shared.language.model.Language;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "MODULE_INTERVIEW_GROUP_LANG",
        indexes = @Index(name = "IX_MIGL_LANGUAGE", columnList = "LANGUAGE_CODE"))
public class ModuleInterviewGroupLanguage {

    @EmbeddedId
    private ModuleInterviewGroupLanguageId id;

    @MapsId("groupId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "GROUP_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_MIGL_GROUP"))
    private ModuleInterviewGroup group;

    @MapsId("languageCode")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "LANGUAGE_CODE", nullable = false, foreignKey = @ForeignKey(name = "FK_MIGL_LANGUAGE"))
    private Language language;

    @Column(name = "GROUP_NAME", nullable = false, length = 300)
    private String groupName;

    protected ModuleInterviewGroupLanguage() {
    }

    public ModuleInterviewGroupLanguageId getId() { return id; }
    public ModuleInterviewGroup getGroup() { return group; }
    public Language getLanguage() { return language; }
    public String getGroupName() { return groupName; }
}
