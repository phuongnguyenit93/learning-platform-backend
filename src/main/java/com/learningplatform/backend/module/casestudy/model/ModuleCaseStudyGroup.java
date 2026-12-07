package com.learningplatform.backend.module.casestudy.model;

import com.learningplatform.backend.module.core.model.LearningModule;
import com.learningplatform.backend.shared.persistence.NumericBooleanConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Check(constraints = "GROUP_NO >= 1 AND IS_ACTIVE IN (0, 1)")
@Table(name = "MODULE_CASESTUDY_GROUP",
        uniqueConstraints = @UniqueConstraint(name = "UQ_MCG_MODULE_GROUP", columnNames = {"MODULE_ID", "GROUP_NO"}),
        indexes = @Index(name = "IX_MCG_MODULE_SORT", columnList = "MODULE_ID, SORT_ORDER, ID"))
public class ModuleCaseStudyGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MODULE_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_MCG_MODULE"))
    private LearningModule module;

    @Column(name = "GROUP_NO", nullable = false)
    private Integer groupNo;

    @Column(name = "SORT_ORDER", nullable = false)
    private Integer sortOrder;

    @Convert(converter = NumericBooleanConverter.class)
    @Column(name = "IS_ACTIVE", nullable = false)
    private Boolean active;

    protected ModuleCaseStudyGroup() {
    }

    public Long getId() { return id; }
    public LearningModule getModule() { return module; }
    public Integer getGroupNo() { return groupNo; }
    public Integer getSortOrder() { return sortOrder; }
    public Boolean getActive() { return active; }
}
