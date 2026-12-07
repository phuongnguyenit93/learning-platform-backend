package com.learningplatform.backend.module.casestudy.model;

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
@Table(name = "MODULE_CASESTUDY_GROUP_LANG",
        indexes = @Index(name = "IX_MCGL_LANGUAGE", columnList = "LANGUAGE_CODE"))
public class ModuleCaseStudyGroupLanguage {

    @EmbeddedId
    private ModuleCaseStudyGroupLanguageId id;

    @MapsId("groupId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "GROUP_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_MCGL_GROUP"))
    private ModuleCaseStudyGroup group;

    @MapsId("languageCode")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "LANGUAGE_CODE", nullable = false, foreignKey = @ForeignKey(name = "FK_MCGL_LANGUAGE"))
    private Language language;

    @Column(name = "GROUP_NAME", nullable = false, length = 300)
    private String groupName;

    protected ModuleCaseStudyGroupLanguage() {
    }

    public ModuleCaseStudyGroupLanguageId getId() { return id; }
    public ModuleCaseStudyGroup getGroup() { return group; }
    public Language getLanguage() { return language; }
    public String getGroupName() { return groupName; }
}
