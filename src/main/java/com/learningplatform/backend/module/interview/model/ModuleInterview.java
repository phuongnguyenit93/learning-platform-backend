package com.learningplatform.backend.module.interview.model;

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
@Check(constraints = "ITEM_INDEX >= 0 AND IS_ACTIVE IN (0, 1)")
@Table(name = "MODULE_INTERVIEW",
        uniqueConstraints = @UniqueConstraint(name = "UQ_MI_GROUP_INDEX", columnNames = {"GROUP_ID", "ITEM_INDEX"}),
        indexes = @Index(name = "IX_MI_GROUP_SORT", columnList = "GROUP_ID, SORT_ORDER, ID"))
public class ModuleInterview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "GROUP_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_MI_GROUP"))
    private ModuleInterviewGroup group;

    @Column(name = "ITEM_INDEX", nullable = false)
    private Integer itemIndex;

    @Column(name = "SORT_ORDER", nullable = false)
    private Integer sortOrder;

    @Convert(converter = NumericBooleanConverter.class)
    @Column(name = "IS_ACTIVE", nullable = false)
    private Boolean active;

    protected ModuleInterview() {
    }

    public Long getId() { return id; }
    public ModuleInterviewGroup getGroup() { return group; }
    public Integer getItemIndex() { return itemIndex; }
    public Integer getSortOrder() { return sortOrder; }
    public Boolean getActive() { return active; }
}
