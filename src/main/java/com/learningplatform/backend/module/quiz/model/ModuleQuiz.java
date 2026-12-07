package com.learningplatform.backend.module.quiz.model;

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
@Check(constraints = "ITEM_INDEX >= 0 AND CORRECT_ANSWER_ID IN ('A', 'B', 'C', 'D') AND IS_ACTIVE IN (0, 1)")
@Table(name = "MODULE_QUIZ",
        uniqueConstraints = @UniqueConstraint(name = "UQ_MQ_GROUP_INDEX", columnNames = {"GROUP_ID", "ITEM_INDEX"}),
        indexes = @Index(name = "IX_MQ_GROUP_SORT", columnList = "GROUP_ID, SORT_ORDER, ID"))
public class ModuleQuiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "GROUP_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_MQ_GROUP"))
    private ModuleQuizGroup group;

    @Column(name = "ITEM_INDEX", nullable = false)
    private Integer itemIndex;

    @Column(name = "CORRECT_ANSWER_ID", nullable = false, length = 1)
    private String correctAnswerId;

    @Column(name = "SORT_ORDER", nullable = false)
    private Integer sortOrder;

    @Convert(converter = NumericBooleanConverter.class)
    @Column(name = "IS_ACTIVE", nullable = false)
    private Boolean active;

    protected ModuleQuiz() {
    }

    public Long getId() { return id; }
    public ModuleQuizGroup getGroup() { return group; }
    public Integer getItemIndex() { return itemIndex; }
    public String getCorrectAnswerId() { return correctAnswerId; }
    public Integer getSortOrder() { return sortOrder; }
    public Boolean getActive() { return active; }
}
