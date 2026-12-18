package com.learningplatform.backend.module.practice.model;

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

/** Language-independent identity and ordering of one module practice brief. */
@Entity
@Immutable
@Check(constraints = "IS_ACTIVE IN (0, 1)")
@Table(name = "MODULE_PRACTICE",
        uniqueConstraints = @UniqueConstraint(
                name = "UQ_MP_MODULE_KEY", columnNames = {"MODULE_ID", "PRACTICE_KEY"}),
        indexes = @Index(name = "IX_MP_MODULE_SORT", columnList = "MODULE_ID, SORT_ORDER, ID"))
public class ModulePractice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MODULE_ID", nullable = false,
            foreignKey = @ForeignKey(name = "FK_MP_MODULE"))
    private LearningModule module;

    @Column(name = "PRACTICE_KEY", nullable = false, length = 150)
    private String practiceKey;

    @Column(name = "SORT_ORDER", nullable = false)
    private Integer sortOrder;

    @Convert(converter = NumericBooleanConverter.class)
    @Column(name = "IS_ACTIVE", nullable = false)
    private Boolean active;

    protected ModulePractice() {
    }

    public Long getId() { return id; }
    public LearningModule getModule() { return module; }
    public String getPracticeKey() { return practiceKey; }
    public Integer getSortOrder() { return sortOrder; }
    public Boolean getActive() { return active; }
}
